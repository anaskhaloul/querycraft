package com.anaskhaloul.querycraft.service;

import com.anaskhaloul.querycraft.api.ChallengeView;
import com.anaskhaloul.querycraft.api.QueryResult;
import com.anaskhaloul.querycraft.domain.Challenge;
import com.anaskhaloul.querycraft.domain.ChallengeCatalog;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class QueryStudioService {
    private static final int ROW_LIMIT=100;
    private final DataSource dataSource;
    private final ChallengeCatalog catalog;
    public QueryStudioService(DataSource dataSource,ChallengeCatalog catalog){this.dataSource=dataSource;this.catalog=catalog;}

    public List<ChallengeView> challenges(){return catalog.all().stream().map(ChallengeView::new).collect(Collectors.toList());}

    public QueryResult run(String sql,String challengeId){
        long started=System.nanoTime();
        try {
            String query=sql.trim();
            if(query.contains(";") || query.contains("--") || query.contains("/*") || query.contains("*/"))
                return failure("Run one SQL statement at a time. Comments and semicolons are not needed in the studio.",started);
            Statement parsed=CCJSqlParserUtil.parse(query);
            if(!(parsed instanceof Select)) return failure("For safety, the studio only runs read-only SELECT queries.",started);
            QueryRows results=execute(query);
            boolean passed=false;
            String message="Query ran successfully.";
            if(challengeId!=null && !challengeId.trim().isEmpty()) {
                Challenge challenge=findChallenge(challengeId);
                QueryRows expected=execute(challenge.getSolutionSql());
                passed=equivalent(results,expected);
                message=passed?"Challenge complete — nice work.":"Query ran. The result does not match the challenge yet; compare the requested columns and rows.";
            }
            return new QueryResult(true,passed,message,(System.nanoTime()-started)/1_000_000,results.total,results.rows.size(),results.columns,results.rows);
        } catch (net.sf.jsqlparser.JSQLParserException ex) {
            return failure("SQL syntax: "+safeParserMessage(ex),started);
        } catch (SQLException ex) {
            return failure(safeDatabaseMessage(ex),started);
        }
    }

    private QueryRows execute(String sql) throws SQLException {
        try(Connection connection=dataSource.getConnection("query_reader","querycraft_reader");
            PreparedStatement statement=connection.prepareStatement(sql)) {
            statement.setQueryTimeout(3);
            statement.setMaxRows(ROW_LIMIT+1);
            try(ResultSet result=statement.executeQuery()) {
                ResultSetMetaData metadata=result.getMetaData(); int count=metadata.getColumnCount();
                List<String> columns=new ArrayList<>(); for(int i=1;i<=count;i++) columns.add(metadata.getColumnLabel(i));
                List<Map<String,Object>> rows=new ArrayList<>(); int total=0;
                while(result.next()) {
                    total++;
                    if(rows.size()>=ROW_LIMIT) continue;
                    Map<String,Object> row=new LinkedHashMap<>();
                    for(int i=1;i<=count;i++) row.put(columns.get(i-1),result.getObject(i));
                    rows.add(row);
                }
                return new QueryRows(columns,rows,total);
            }
        }
    }

    private boolean equivalent(QueryRows actual,QueryRows expected) {
        List<String> actualColumns=actual.columns.stream().map(String::toLowerCase).collect(Collectors.toList());
        List<String> expectedColumns=expected.columns.stream().map(String::toLowerCase).collect(Collectors.toList());
        if(!actualColumns.equals(expectedColumns) || actual.total!=expected.total) return false;
        List<String> actualRows=actual.rows.stream().map(this::signature).collect(Collectors.toList());
        List<String> expectedRows=expected.rows.stream().map(this::signature).collect(Collectors.toList());
        return actualRows.equals(expectedRows);
    }

    private String signature(Map<String,Object> row) {
        return row.entrySet().stream().sorted(Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER))
            .map(entry->entry.getKey().toLowerCase()+"="+canonical(entry.getValue())).collect(Collectors.joining("|"));
    }
    private String canonical(Object value) {
        if(value==null)return "∅";
        if(value instanceof BigDecimal)return ((BigDecimal)value).stripTrailingZeros().toPlainString();
        if(value instanceof java.sql.Date)return ((java.sql.Date)value).toLocalDate().toString();
        return String.valueOf(value);
    }
    private Challenge findChallenge(String id){return catalog.find(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Challenge not found."));}
    private QueryResult failure(String message,long started){return new QueryResult(false,false,message,(System.nanoTime()-started)/1_000_000,0,0,Collections.emptyList(),Collections.emptyList());}
    private String safeParserMessage(Exception error){String message=error.getMessage();return message==null?"Check the query syntax.":message.replaceAll("(?s)\\s+at line.*$","").replaceAll("(?s)\\s+Encountered.*$","").trim();}
    private String safeDatabaseMessage(SQLException error) {
        String message=error.getMessage()==null?"Query could not be run.":error.getMessage();
        if(message.toLowerCase().contains("timeout"))return "That query took too long. Try narrowing the results with WHERE or LIMIT.";
        if(message.toLowerCase().contains("not found") || message.toLowerCase().contains("does not exist"))return "A table or column was not found. Check the schema panel for exact names.";
        return message.length()>240?message.substring(0,240):message;
    }
    private static class QueryRows { final List<String> columns; final List<Map<String,Object>> rows; final int total; QueryRows(List<String> columns,List<Map<String,Object>> rows,int total){this.columns=columns;this.rows=rows;this.total=total;} }
}

package com.anaskhaloul.querycraft.api;

import java.util.List;
import java.util.Map;

public class QueryResult {
    private final boolean success,challengePassed; private final String message;
    private final long executionMs; private final int rowCount,displayedRows;
    private final List<String> columns; private final List<Map<String,Object>> rows;
    public QueryResult(boolean success,boolean challengePassed,String message,long executionMs,int rowCount,int displayedRows,List<String> columns,List<Map<String,Object>> rows){
        this.success=success;this.challengePassed=challengePassed;this.message=message;this.executionMs=executionMs;this.rowCount=rowCount;this.displayedRows=displayedRows;this.columns=columns;this.rows=rows;
    }
    public boolean isSuccess(){return success;} public boolean isChallengePassed(){return challengePassed;} public String getMessage(){return message;}
    public long getExecutionMs(){return executionMs;} public int getRowCount(){return rowCount;} public int getDisplayedRows(){return displayedRows;}
    public List<String> getColumns(){return columns;} public List<Map<String,Object>> getRows(){return rows;}
}

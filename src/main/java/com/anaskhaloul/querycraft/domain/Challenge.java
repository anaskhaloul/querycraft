package com.anaskhaloul.querycraft.domain;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Challenge {
    private final String id, title, track, difficulty, description, concept, starterSql, hint, solutionSql;
    private final int order, estimatedMinutes;
    private final List<String> tables;
    public Challenge(String id,int order,String title,String track,String difficulty,int estimatedMinutes,String description,String concept,List<String> tables,String starterSql,String hint,String solutionSql) {
        this.id=id;this.order=order;this.title=title;this.track=track;this.difficulty=difficulty;this.estimatedMinutes=estimatedMinutes;
        this.description=description;this.concept=concept;this.tables=Collections.unmodifiableList(tables);this.starterSql=starterSql;this.hint=hint;this.solutionSql=solutionSql;
    }
    public static List<String> tables(String... names){return Arrays.asList(names);}
    public String getId(){return id;} public int getOrder(){return order;} public String getTitle(){return title;} public String getTrack(){return track;}
    public String getDifficulty(){return difficulty;} public int getEstimatedMinutes(){return estimatedMinutes;} public String getDescription(){return description;}
    public String getConcept(){return concept;} public List<String> getTables(){return tables;} public String getStarterSql(){return starterSql;}
    public String getHint(){return hint;} public String getSolutionSql(){return solutionSql;}
}

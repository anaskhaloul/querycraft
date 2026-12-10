package com.anaskhaloul.querycraft.api;

import com.anaskhaloul.querycraft.domain.Challenge;
import java.util.List;

public class ChallengeView {
    private final String id,title,track,difficulty,description,concept,starterSql,hint;
    private final int order,estimatedMinutes;
    private final List<String> tables;
    public ChallengeView(Challenge c){id=c.getId();title=c.getTitle();track=c.getTrack();difficulty=c.getDifficulty();description=c.getDescription();concept=c.getConcept();starterSql=c.getStarterSql();hint=c.getHint();order=c.getOrder();estimatedMinutes=c.getEstimatedMinutes();tables=c.getTables();}
    public String getId(){return id;} public String getTitle(){return title;} public String getTrack(){return track;} public String getDifficulty(){return difficulty;}
    public String getDescription(){return description;} public String getConcept(){return concept;} public String getStarterSql(){return starterSql;}
    public String getHint(){return hint;} public int getOrder(){return order;} public int getEstimatedMinutes(){return estimatedMinutes;} public List<String> getTables(){return tables;}
}

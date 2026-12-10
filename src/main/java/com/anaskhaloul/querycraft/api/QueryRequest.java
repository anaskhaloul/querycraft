package com.anaskhaloul.querycraft.api;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class QueryRequest {
    @NotBlank @Size(max=12000) private String sql;
    private String challengeId;
    public String getSql(){return sql;} public String getChallengeId(){return challengeId;}
}

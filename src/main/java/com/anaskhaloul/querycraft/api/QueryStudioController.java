package com.anaskhaloul.querycraft.api;

import com.anaskhaloul.querycraft.service.QueryStudioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
public class QueryStudioController {
    private final QueryStudioService service;
    public QueryStudioController(QueryStudioService service){this.service=service;}
    @GetMapping("/challenges") public List<ChallengeView> challenges(){return service.challenges();}
    @PostMapping("/query") @ResponseStatus(HttpStatus.OK) public QueryResult run(@Valid @RequestBody QueryRequest request){return service.run(request.getSql(),request.getChallengeId());}
}

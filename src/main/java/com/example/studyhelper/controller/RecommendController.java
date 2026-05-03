package com.example.studyhelper.controller;

import com.example.studyhelper.config.RequestContext;
import com.example.studyhelper.service.RecommendService;
import com.example.studyhelper.utils.Result;
import com.example.studyhelper.vo.recommend.RecommendItemVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    private final RecommendService recommendService;

    public RecommendController(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    @GetMapping
    public Result<List<RecommendItemVO>> list(@RequestParam(required = false) String subject) {
        return Result.success(recommendService.getRecommendations(RequestContext.getUserId(), subject));
    }
}

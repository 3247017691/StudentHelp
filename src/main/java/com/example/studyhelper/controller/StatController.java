package com.example.studyhelper.controller;

import com.example.studyhelper.config.RequestContext;
import com.example.studyhelper.service.StatService;
import com.example.studyhelper.utils.Result;
import com.example.studyhelper.vo.stat.DailyStatVO;
import com.example.studyhelper.vo.stat.SubjectStatVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stat")
public class StatController {

    private final StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    @GetMapping("/daily")
    public Result<DailyStatVO> daily() {
        return Result.success(statService.getDailyStat(RequestContext.getUserId()));
    }

    @GetMapping("/subject")
    public Result<List<SubjectStatVO>> subject() {
        return Result.success(statService.getSubjectStat(RequestContext.getUserId()));
    }
}

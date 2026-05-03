package com.example.studyhelper.controller;

import com.example.studyhelper.config.RequestContext;
import com.example.studyhelper.dto.ai.AiAnalysisRequestDTO;
import com.example.studyhelper.service.AiAnalysisService;
import com.example.studyhelper.utils.Result;
import com.example.studyhelper.vo.ai.AiAnalysisVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAnalysisService aiAnalysisService;

    public AiController(AiAnalysisService aiAnalysisService) {
        this.aiAnalysisService = aiAnalysisService;
    }

    @PostMapping("/analyze")
    public Result<AiAnalysisVO> analyze(@Valid @RequestBody AiAnalysisRequestDTO dto) {
        return Result.success("分析成功", aiAnalysisService.analyze(RequestContext.getUserId(), dto));
    }
}

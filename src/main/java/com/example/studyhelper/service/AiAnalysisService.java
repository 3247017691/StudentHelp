package com.example.studyhelper.service;

import com.example.studyhelper.dto.ai.AiAnalysisRequestDTO;
import com.example.studyhelper.vo.ai.AiAnalysisVO;

public interface AiAnalysisService {

    AiAnalysisVO analyze(Long userId, AiAnalysisRequestDTO dto);
}

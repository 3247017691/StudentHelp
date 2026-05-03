package com.example.studyhelper.service;

import com.example.studyhelper.vo.recommend.RecommendItemVO;

import java.util.List;

public interface RecommendService {

    List<RecommendItemVO> getRecommendations(Long userId, String subject);
}

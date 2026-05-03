package com.example.studyhelper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.studyhelper.entity.LearningMaterial;
import com.example.studyhelper.entity.WrongQuestion;
import com.example.studyhelper.mapper.LearningMaterialMapper;
import com.example.studyhelper.mapper.WrongQuestionMapper;
import com.example.studyhelper.service.RecommendService;
import com.example.studyhelper.vo.recommend.RecommendItemVO;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RecommendServiceImpl implements RecommendService {

    private static final Function<LearningMaterial, RecommendItemVO> TO_VO = m -> {
        RecommendItemVO vo = new RecommendItemVO();
        vo.setId(m.getId());
        vo.setTitle(m.getTitle());
        vo.setSubject(m.getSubject());
        vo.setContent(m.getContent());
        vo.setUrl(m.getUrl());
        vo.setTags(m.getTags());
        vo.setDifficulty(m.getDifficulty());
        return vo;
    };

    private final WrongQuestionMapper wrongQuestionMapper;
    private final LearningMaterialMapper learningMaterialMapper;

    public RecommendServiceImpl(WrongQuestionMapper wrongQuestionMapper, LearningMaterialMapper learningMaterialMapper) {
        this.wrongQuestionMapper = wrongQuestionMapper;
        this.learningMaterialMapper = learningMaterialMapper;
    }

    @Override
    public List<RecommendItemVO> getRecommendations(Long userId, String subject) {
        List<String> topTags = extractTopTags(userId);
        if (topTags.isEmpty()) {
            return getDefaultRecommendations(subject);
        }
        List<LearningMaterial> materials = loadMaterials(subject);
        return materials.stream()
                .collect(Collectors.toMap(Function.identity(), m -> matchTags(m.getTags(), topTags)))
                .entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .sorted(Map.Entry.<LearningMaterial, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .map(Map.Entry::getKey)
                .map(TO_VO)
                .collect(Collectors.toList());
    }

    private List<String> extractTopTags(Long userId) {
        List<WrongQuestion> wrongs = wrongQuestionMapper.selectList(
                new LambdaQueryWrapper<WrongQuestion>().eq(WrongQuestion::getUserId, userId));
        Map<String, Long> tagCounts = wrongs.stream()
                .flatMap(q -> splitTags(q.getTags()).stream())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return tagCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private List<LearningMaterial> loadMaterials(String subject) {
        LambdaQueryWrapper<LearningMaterial> qw = new LambdaQueryWrapper<>();
        if (subject != null && !subject.trim().isEmpty()) {
            qw.eq(LearningMaterial::getSubject, subject);
        }
        return learningMaterialMapper.selectPage(new Page<>(1, 100), qw).getRecords();
    }

    private List<RecommendItemVO> getDefaultRecommendations(String subject) {
        return loadMaterials(subject).stream()
                .limit(5)
                .map(TO_VO)
                .collect(Collectors.toList());
    }

    private List<String> splitTags(String tags) {
        if (tags == null || tags.trim().isEmpty()) return Collections.emptyList();
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private int matchTags(String materialTags, List<String> topTags) {
        return (int) splitTags(materialTags).stream()
                .filter(topTags::contains)
                .count();
    }
}
package com.example.studyhelper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.studyhelper.entity.LearningRecord;
import com.example.studyhelper.entity.WrongQuestion;
import com.example.studyhelper.mapper.LearningRecordMapper;
import com.example.studyhelper.mapper.WrongQuestionMapper;
import com.example.studyhelper.service.StatService;
import com.example.studyhelper.vo.stat.DailyStatVO;
import com.example.studyhelper.vo.stat.SubjectStatVO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class StatServiceImpl implements StatService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MM-dd");

    private final LearningRecordMapper learningRecordMapper;
    private final WrongQuestionMapper wrongQuestionMapper;

    public StatServiceImpl(LearningRecordMapper learningRecordMapper, WrongQuestionMapper wrongQuestionMapper) {
        this.learningRecordMapper = learningRecordMapper;
        this.wrongQuestionMapper = wrongQuestionMapper;
    }

    @Override
    public DailyStatVO getDailyStat(Long userId) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6);

        Map<LocalDate, Integer> durationByDate = new LinkedHashMap<>();
        IntStream.range(0, 7).forEach(i -> durationByDate.put(startDate.plusDays(i), 0));

        learningRecordMapper.selectList(new LambdaQueryWrapper<LearningRecord>()
                        .eq(LearningRecord::getUserId, userId)
                        .between(LearningRecord::getRecordDate, startDate, endDate))
                .forEach(r -> durationByDate.computeIfPresent(r.getRecordDate(), (d, v) -> v + r.getDuration()));

        List<String> dates = durationByDate.keySet().stream().map(DATE_FMT::format).collect(Collectors.toList());
        List<Integer> durations = List.copyOf(durationByDate.values());
        return new DailyStatVO(dates, durations);
    }

    @Override
    public List<SubjectStatVO> getSubjectStat(Long userId) {
        return wrongQuestionMapper.selectList(
                        new LambdaQueryWrapper<WrongQuestion>().eq(WrongQuestion::getUserId, userId))
                .stream()
                .collect(Collectors.groupingBy(WrongQuestion::getSubject, LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new SubjectStatVO(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }
}
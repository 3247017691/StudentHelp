package com.example.studyhelper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.studyhelper.common.BusinessException;
import com.example.studyhelper.common.ResultCode;
import com.example.studyhelper.dto.wrong.WrongCreateDTO;
import com.example.studyhelper.entity.WrongQuestion;
import com.example.studyhelper.mapper.WrongQuestionMapper;
import com.example.studyhelper.service.WrongService;
import com.example.studyhelper.vo.wrong.WrongItemVO;
import com.example.studyhelper.vo.wrong.WrongPageVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WrongServiceImpl implements WrongService {

    private static final Logger log = LoggerFactory.getLogger(WrongServiceImpl.class);

    private static final Function<WrongQuestion, WrongItemVO> TO_VO = q -> {
        WrongItemVO vo = new WrongItemVO();
        vo.setWrongId(q.getId());
        vo.setSubject(q.getSubject());
        vo.setQuestionText(q.getQuestionText());
        vo.setWrongAnswer(q.getWrongAnswer());
        vo.setCorrectAnswer(q.getCorrectAnswer());
        vo.setErrorReason(q.getErrorReason());
        vo.setTags(q.getTags());
        vo.setCreateTime(q.getCreateTime());
        return vo;
    };

    private final WrongQuestionMapper wrongQuestionMapper;

    public WrongServiceImpl(WrongQuestionMapper wrongQuestionMapper) {
        this.wrongQuestionMapper = wrongQuestionMapper;
    }

    @Override
    public WrongItemVO addWrongQuestion(Long userId, WrongCreateDTO dto) {
        WrongQuestion q = new WrongQuestion();
        q.setUserId(userId);
        applyDto(q, dto);
        wrongQuestionMapper.insert(q);
        log.info("用户{}添加错题: id={}, subject={}", userId, q.getId(), q.getSubject());
        return TO_VO.apply(q);
    }

    @Override
    public WrongItemVO getWrongQuestion(Long userId, Long wrongId) {
        return TO_VO.apply(getOwned(userId, wrongId));
    }

    @Override
    public WrongItemVO updateWrongQuestion(Long userId, Long wrongId, WrongCreateDTO dto) {
        WrongQuestion q = getOwned(userId, wrongId);
        applyDto(q, dto);
        wrongQuestionMapper.updateById(q);
        log.info("用户{}更新错题: id={}", userId, wrongId);
        return TO_VO.apply(q);
    }

    @Override
    public WrongPageVO listWrongQuestions(Long userId, String subject, long page, long size) {
        LambdaQueryWrapper<WrongQuestion> qw = new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId)
                .orderByDesc(WrongQuestion::getCreateTime);
        if (subject != null && !subject.trim().isEmpty()) {
            qw.eq(WrongQuestion::getSubject, subject);
        }
        Page<WrongQuestion> result = wrongQuestionMapper.selectPage(new Page<>(page, size), qw);
        WrongPageVO vo = new WrongPageVO();
        vo.setTotal(result.getTotal());
        vo.setPage(result.getCurrent());
        vo.setSize(result.getSize());
        vo.setRecords(result.getRecords().stream().map(TO_VO).collect(Collectors.toList()));
        return vo;
    }

    @Override
    public void deleteWrongQuestion(Long userId, Long wrongId) {
        getOwned(userId, wrongId);
        wrongQuestionMapper.deleteById(wrongId);
        log.info("用户{}删除错题: id={}", userId, wrongId);
    }

    private WrongQuestion getOwned(Long userId, Long wrongId) {
        return Optional.ofNullable(wrongQuestionMapper.selectById(wrongId))
                .filter(q -> q.getUserId().equals(userId))
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "错题不存在"));
    }

    private void applyDto(WrongQuestion q, WrongCreateDTO dto) {
        q.setSubject(dto.getSubject());
        q.setQuestionText(dto.getQuestionText());
        q.setWrongAnswer(dto.getWrongAnswer());
        q.setCorrectAnswer(dto.getCorrectAnswer());
        q.setErrorReason(dto.getErrorReason());
        q.setTags(dto.getTags());
    }
}
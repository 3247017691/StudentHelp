package com.example.studyhelper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.studyhelper.common.BusinessException;
import com.example.studyhelper.common.ResultCode;
import com.example.studyhelper.dto.plan.PlanCheckDTO;
import com.example.studyhelper.dto.plan.PlanCreateDTO;
import com.example.studyhelper.dto.plan.PlanUpdateDTO;
import com.example.studyhelper.entity.LearningRecord;
import com.example.studyhelper.entity.StudyPlan;
import com.example.studyhelper.mapper.LearningRecordMapper;
import com.example.studyhelper.mapper.StudyPlanMapper;
import com.example.studyhelper.service.PlanService;
import com.example.studyhelper.vo.plan.PlanVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PlanServiceImpl implements PlanService {

    private static final Logger log = LoggerFactory.getLogger(PlanServiceImpl.class);

    private static final int STATUS_NOT_STARTED = 0;
    private static final int STATUS_IN_PROGRESS = 1;
    private static final int STATUS_COMPLETED   = 2;

    private static final Function<StudyPlan, PlanVO> TO_PLAN_VO = plan -> {
        PlanVO vo = new PlanVO();
        vo.setPlanId(plan.getId());
        vo.setTitle(plan.getTitle());
        vo.setSubject(plan.getSubject());
        vo.setTargetMinutes(plan.getTargetMinutes());
        vo.setCompletedMinutes(plan.getCompletedMinutes());
        vo.setStatus(plan.getStatus());
        vo.setPlanDate(plan.getPlanDate());
        vo.setCreateTime(plan.getCreateTime());
        return vo;
    };

    private final StudyPlanMapper studyPlanMapper;
    private final LearningRecordMapper learningRecordMapper;

    public PlanServiceImpl(StudyPlanMapper studyPlanMapper, LearningRecordMapper learningRecordMapper) {
        this.studyPlanMapper = studyPlanMapper;
        this.learningRecordMapper = learningRecordMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlanVO createPlan(Long userId, PlanCreateDTO dto) {
        StudyPlan plan = applyPlanValues(new StudyPlan(), userId, dto.getTitle(),
                dto.getSubject(), dto.getTargetMinutes(), dto.getPlanDate());
        plan.setStatus(STATUS_NOT_STARTED);
        plan.setCompletedMinutes(0);
        studyPlanMapper.insert(plan);
        log.info("用户{}创建计划: id={}, title={}", userId, plan.getId(), plan.getTitle());
        return TO_PLAN_VO.apply(plan);
    }

    @Override
    public List<PlanVO> listPlans(Long userId, LocalDate planDate, Integer status) {
        LambdaQueryWrapper<StudyPlan> qw = new LambdaQueryWrapper<StudyPlan>()
                .eq(StudyPlan::getUserId, userId)
                .orderByDesc(StudyPlan::getPlanDate)
                .orderByDesc(StudyPlan::getCreateTime);
        if (planDate != null) qw.eq(StudyPlan::getPlanDate, planDate);
        if (status != null)   qw.eq(StudyPlan::getStatus, status);
        return studyPlanMapper.selectList(qw).stream().map(TO_PLAN_VO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlanVO updatePlan(Long userId, Long planId, PlanUpdateDTO dto) {
        StudyPlan plan = getOwnedPlan(userId, planId);
        if (plan.getCompletedMinutes() > dto.getTargetMinutes()) {
            throw new BusinessException(ResultCode.BAD_REQUEST,
                    "目标时长不能低于已完成时长(" + plan.getCompletedMinutes() + "分钟)");
        }
        applyPlanValues(plan, userId, dto.getTitle(), dto.getSubject(), dto.getTargetMinutes(), dto.getPlanDate());
        plan.setStatus(resolvePlanStatus(plan.getCompletedMinutes(), dto.getTargetMinutes()));
        studyPlanMapper.updateById(plan);
        log.info("用户{}更新计划: id={}", userId, planId);
        return TO_PLAN_VO.apply(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePlan(Long userId, Long planId) {
        StudyPlan plan = getOwnedPlan(userId, planId);
        learningRecordMapper.delete(new LambdaQueryWrapper<LearningRecord>()
                .eq(LearningRecord::getPlanId, planId).eq(LearningRecord::getUserId, userId));
        studyPlanMapper.deleteById(plan.getId());
        log.info("用户{}删除计划: id={}, deletedRecords={}", userId, planId, 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlanVO checkPlan(Long userId, Long planId, PlanCheckDTO dto) {
        StudyPlan plan = getOwnedPlanWithLock(userId, planId);
        int remaining = plan.getTargetMinutes() - plan.getCompletedMinutes();
        if (remaining <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该计划已完成，无需继续打卡");
        }
        int actualMinutes = Math.min(dto.getMinutes(), remaining);
        int completed = plan.getCompletedMinutes() + actualMinutes;
        plan.setCompletedMinutes(completed);
        plan.setStatus(resolvePlanStatus(completed, plan.getTargetMinutes()));
        studyPlanMapper.updateById(plan);

        insertLearningRecord(userId, plan, actualMinutes);
        log.info("用户{}打卡: planId={}, minutes={}, actual={}", userId, planId, dto.getMinutes(), actualMinutes);
        return TO_PLAN_VO.apply(plan);
    }

    private StudyPlan getOwnedPlan(Long userId, Long planId) {
        return Optional.ofNullable(studyPlanMapper.selectById(planId))
                .filter(plan -> plan.getUserId().equals(userId))
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "计划不存在"));
    }

    private StudyPlan getOwnedPlanWithLock(Long userId, Long planId) {
        LambdaQueryWrapper<StudyPlan> qw = new LambdaQueryWrapper<StudyPlan>()
                .eq(StudyPlan::getId, planId).eq(StudyPlan::getUserId, userId).last("FOR UPDATE");
        return studyPlanMapper.selectList(qw).stream()
                .findFirst()
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "计划不存在"));
    }

    private StudyPlan applyPlanValues(StudyPlan plan, Long userId, String title, String subject,
                                       Integer targetMinutes, LocalDate planDate) {
        plan.setUserId(userId);
        plan.setTitle(title);
        plan.setSubject(subject);
        plan.setTargetMinutes(targetMinutes);
        plan.setPlanDate(planDate == null ? LocalDate.now() : planDate);
        return plan;
    }

    private void insertLearningRecord(Long userId, StudyPlan plan, int duration) {
        LearningRecord record = new LearningRecord();
        record.setPlanId(plan.getId());
        record.setUserId(userId);
        record.setSubject(plan.getSubject());
        record.setDuration(duration);
        record.setRecordDate(LocalDate.now());
        learningRecordMapper.insert(record);
    }

    private int resolvePlanStatus(int completedMinutes, int targetMinutes) {
        if (completedMinutes <= 0) return STATUS_NOT_STARTED;
        if (completedMinutes >= targetMinutes) return STATUS_COMPLETED;
        return STATUS_IN_PROGRESS;
    }
}
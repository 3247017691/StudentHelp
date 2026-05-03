package com.example.studyhelper.service;

import com.example.studyhelper.dto.plan.PlanCheckDTO;
import com.example.studyhelper.dto.plan.PlanCreateDTO;
import com.example.studyhelper.dto.plan.PlanUpdateDTO;
import com.example.studyhelper.vo.plan.PlanVO;

import java.time.LocalDate;
import java.util.List;

public interface PlanService {

    PlanVO createPlan(Long userId, PlanCreateDTO dto);

    List<PlanVO> listPlans(Long userId, LocalDate planDate, Integer status);

    PlanVO updatePlan(Long userId, Long planId, PlanUpdateDTO dto);

    void deletePlan(Long userId, Long planId);

    PlanVO checkPlan(Long userId, Long planId, PlanCheckDTO dto);
}

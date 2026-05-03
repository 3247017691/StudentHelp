package com.example.studyhelper.controller;

import com.example.studyhelper.config.RequestContext;
import com.example.studyhelper.dto.plan.PlanCheckDTO;
import com.example.studyhelper.dto.plan.PlanCreateDTO;
import com.example.studyhelper.dto.plan.PlanUpdateDTO;
import com.example.studyhelper.service.PlanService;
import com.example.studyhelper.utils.Result;
import com.example.studyhelper.vo.plan.PlanVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/plan")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @PostMapping("/add")
    public Result<PlanVO> create(@Valid @RequestBody PlanCreateDTO dto) {
        return Result.success("计划创建成功", planService.createPlan(RequestContext.getUserId(), dto));
    }

    @GetMapping("/list")
    public Result<List<PlanVO>> list(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate planDate,
            @RequestParam(required = false) Integer status) {
        return Result.success(planService.listPlans(RequestContext.getUserId(), planDate, status));
    }

    @PutMapping("/{planId}")
    public Result<PlanVO> update(@PathVariable Long planId, @Valid @RequestBody PlanUpdateDTO dto) {
        return Result.success("计划更新成功", planService.updatePlan(RequestContext.getUserId(), planId, dto));
    }

    @DeleteMapping("/{planId}")
    public Result<Void> delete(@PathVariable Long planId) {
        planService.deletePlan(RequestContext.getUserId(), planId);
        return Result.success("删除成功", null);
    }

    @PutMapping("/check/{planId}")
    public Result<PlanVO> check(@PathVariable Long planId, @Valid @RequestBody PlanCheckDTO dto) {
        return Result.success("打卡成功", planService.checkPlan(RequestContext.getUserId(), planId, dto));
    }
}

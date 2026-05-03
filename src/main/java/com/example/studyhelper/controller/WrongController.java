package com.example.studyhelper.controller;

import com.example.studyhelper.config.RequestContext;
import com.example.studyhelper.dto.wrong.WrongCreateDTO;
import com.example.studyhelper.service.WrongService;
import com.example.studyhelper.utils.Result;
import com.example.studyhelper.vo.wrong.WrongItemVO;
import com.example.studyhelper.vo.wrong.WrongPageVO;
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

@Validated
@RestController
@RequestMapping("/api/wrong")
public class WrongController {

    private final WrongService wrongService;

    public WrongController(WrongService wrongService) {
        this.wrongService = wrongService;
    }

    @PostMapping("/add")
    public Result<WrongItemVO> add(@Valid @RequestBody WrongCreateDTO dto) {
        return Result.success("错题添加成功", wrongService.addWrongQuestion(RequestContext.getUserId(), dto));
    }

    @GetMapping("/{wrongId}")
    public Result<WrongItemVO> detail(@PathVariable Long wrongId) {
        return Result.success(wrongService.getWrongQuestion(RequestContext.getUserId(), wrongId));
    }

    @GetMapping("/list")
    public Result<WrongPageVO> list(
            @RequestParam(required = false) String subject,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.success(wrongService.listWrongQuestions(RequestContext.getUserId(), subject, page, size));
    }

    @PutMapping("/{wrongId}")
    public Result<WrongItemVO> update(@PathVariable Long wrongId, @Valid @RequestBody WrongCreateDTO dto) {
        return Result.success("错题更新成功", wrongService.updateWrongQuestion(RequestContext.getUserId(), wrongId, dto));
    }

    @DeleteMapping("/{wrongId}")
    public Result<Void> delete(@PathVariable Long wrongId) {
        wrongService.deleteWrongQuestion(RequestContext.getUserId(), wrongId);
        return Result.success("删除成功", null);
    }
}

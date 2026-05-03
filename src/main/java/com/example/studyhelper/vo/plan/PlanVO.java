package com.example.studyhelper.vo.plan;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PlanVO {

    private Long planId;
    private String title;
    private String subject;
    private Integer targetMinutes;
    private Integer completedMinutes;
    private Integer status;
    private LocalDate planDate;
    private LocalDateTime createTime;
}

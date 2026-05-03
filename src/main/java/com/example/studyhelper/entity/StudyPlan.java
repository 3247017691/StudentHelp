package com.example.studyhelper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("study_plan")
public class StudyPlan {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String subject;
    private Integer targetMinutes;
    private Integer completedMinutes;
    private Integer status;
    private LocalDate planDate;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

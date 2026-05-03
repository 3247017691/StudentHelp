package com.example.studyhelper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("learning_material")
public class LearningMaterial {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String subject;
    private String content;
    private String url;
    private String tags;
    private String difficulty;
    private LocalDateTime createTime;
}

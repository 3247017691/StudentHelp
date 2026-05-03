package com.example.studyhelper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wrong_question")
public class WrongQuestion {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String subject;
    private String questionText;
    private String wrongAnswer;
    private String correctAnswer;
    private String errorReason;
    private String tags;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

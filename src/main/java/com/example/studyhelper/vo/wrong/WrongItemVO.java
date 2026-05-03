package com.example.studyhelper.vo.wrong;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WrongItemVO {

    private Long wrongId;
    private String subject;
    private String questionText;
    private String wrongAnswer;
    private String correctAnswer;
    private String errorReason;
    private String tags;
    private LocalDateTime createTime;
}

package com.example.studyhelper.dto.wrong;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class WrongCreateDTO {

    @NotBlank(message = "科目不能为空")
    @Size(max = 50, message = "科目长度不能超过50")
    private String subject;

    @NotBlank(message = "题目不能为空")
    @Size(max = 2000, message = "题目内容不能超过2000字")
    private String questionText;

    @NotBlank(message = "错误答案不能为空")
    @Size(max = 2000, message = "错误答案不能超过2000字")
    private String wrongAnswer;

    @NotBlank(message = "正确答案不能为空")
    @Size(max = 2000, message = "正确答案不能超过2000字")
    private String correctAnswer;

    @Size(max = 1000, message = "错误原因不能超过1000字")
    private String errorReason;

    @Size(max = 200, message = "标签不能超过200字")
    private String tags;
}

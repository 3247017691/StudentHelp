package com.example.studyhelper.dto.plan;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDate;

@Data
public class PlanUpdateDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最长100字")
    private String title;

    @NotBlank(message = "科目不能为空")
    @Size(max = 50, message = "科目长度不能超过50")
    private String subject;

    @NotNull(message = "目标时长不能为空")
    @Min(value = 1, message = "目标时长必须大于0")
    @Max(value = 1440, message = "目标时长不能超过1440分钟")
    private Integer targetMinutes;

    @NotNull(message = "计划日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate planDate;
}

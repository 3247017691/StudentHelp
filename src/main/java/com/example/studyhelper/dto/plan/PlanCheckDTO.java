package com.example.studyhelper.dto.plan;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class PlanCheckDTO {

    @NotNull(message = "打卡时长不能为空")
    @Min(value = 1, message = "打卡时长必须大于0")
    @Max(value = 600, message = "单次打卡时长不能超过600分钟")
    private Integer minutes;
}

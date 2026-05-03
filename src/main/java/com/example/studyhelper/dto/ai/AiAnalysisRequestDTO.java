package com.example.studyhelper.dto.ai;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class AiAnalysisRequestDTO {

    @NotBlank(message = "AI接口地址不能为空")
    @Size(max = 500, message = "AI接口地址不能超过500字")
    private String baseUrl;

    @NotBlank(message = "API Key不能为空")
    @Size(max = 500, message = "API Key不能超过500字")
    private String apiKey;

    @NotBlank(message = "模型名称不能为空")
    @Size(max = 100, message = "模型名称不能超过100字")
    private String model;

    @Size(max = 2000, message = "补充说明不能超过2000字")
    private String extraPrompt;
}

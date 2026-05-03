package com.example.studyhelper.vo.recommend;

import lombok.Data;

@Data
public class RecommendItemVO {

    private Long id;
    private String title;
    private String subject;
    private String content;
    private String url;
    private String tags;
    private String difficulty;
}

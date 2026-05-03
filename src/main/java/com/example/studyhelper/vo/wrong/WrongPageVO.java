package com.example.studyhelper.vo.wrong;

import lombok.Data;

import java.util.List;

@Data
public class WrongPageVO {

    private Long total;
    private Long page;
    private Long size;
    private List<WrongItemVO> records;
}

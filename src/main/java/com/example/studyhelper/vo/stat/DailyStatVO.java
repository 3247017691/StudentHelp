package com.example.studyhelper.vo.stat;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DailyStatVO {

    private List<String> dates;
    private List<Integer> durations;
}

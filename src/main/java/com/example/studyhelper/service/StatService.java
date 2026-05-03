package com.example.studyhelper.service;

import com.example.studyhelper.vo.stat.DailyStatVO;
import com.example.studyhelper.vo.stat.SubjectStatVO;

import java.util.List;

public interface StatService {

    DailyStatVO getDailyStat(Long userId);

    List<SubjectStatVO> getSubjectStat(Long userId);
}

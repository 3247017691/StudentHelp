package com.example.studyhelper.service;

import com.example.studyhelper.dto.wrong.WrongCreateDTO;
import com.example.studyhelper.vo.wrong.WrongItemVO;
import com.example.studyhelper.vo.wrong.WrongPageVO;

public interface WrongService {

    WrongItemVO addWrongQuestion(Long userId, WrongCreateDTO dto);

    WrongItemVO getWrongQuestion(Long userId, Long wrongId);

    WrongItemVO updateWrongQuestion(Long userId, Long wrongId, WrongCreateDTO dto);

    WrongPageVO listWrongQuestions(Long userId, String subject, long page, long size);

    void deleteWrongQuestion(Long userId, Long wrongId);
}

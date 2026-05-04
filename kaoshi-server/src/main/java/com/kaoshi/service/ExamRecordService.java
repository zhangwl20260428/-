package com.kaoshi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.ExamAnswer;
import com.kaoshi.entity.ExamRecord;

import java.util.List;

public interface ExamRecordService extends IService<ExamRecord> {

    PageResult<ExamRecord> pageRecord(Page<ExamRecord> page, Long userId);

    ExamRecord getRecordDetail(Long id);

    ExamRecord startExam(Long paperId, Long userId);

    boolean submitExam(Long recordId, List<ExamAnswer> answers);

    boolean markExam(Long recordId, List<ExamAnswer> markedAnswers);

    List<ExamRecord> getRecordsByUserId(Long userId);

    List<ExamRecord> getAllRecords();
}

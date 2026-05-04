package com.kaoshi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.Question;

import java.util.List;

public interface QuestionService extends IService<Question> {

    PageResult<Question> pageQuestion(Page<Question> page, String questionType, String keyword);

    boolean addQuestion(Question question);

    boolean updateQuestion(Question question);

    boolean deleteQuestion(Long id);

    List<Question> getQuestionsByPaperId(Long paperId);

    List<Question> getUnusedQuestions();
}

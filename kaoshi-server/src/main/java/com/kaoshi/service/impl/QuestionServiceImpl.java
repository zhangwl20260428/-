package com.kaoshi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.Question;
import com.kaoshi.mapper.QuestionMapper;
import com.kaoshi.service.QuestionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Override
    public PageResult<Question> pageQuestion(Page<Question> page, String questionType, String keyword) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(questionType)) {
            wrapper.eq(Question::getQuestionType, questionType);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Question::getQuestionText, keyword);
        }
        wrapper.orderByDesc(Question::getCreateTime);

        Page<Question> resultPage = this.page(page, wrapper);
        return new PageResult<>(resultPage.getRecords(), resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addQuestion(Question question) {
        if (question.getScore() == null) {
            question.setScore(2);
        }
        question.setIsUsed(0);
        return this.save(question);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateQuestion(Question question) {
        Question existing = this.getById(question.getId());
        if (existing == null) {
            throw new RuntimeException("试题不存在");
        }
        if (existing.getIsUsed() == 1) {
            throw new RuntimeException("题目已被试卷使用，不允许修改");
        }
        return this.updateById(question);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteQuestion(Long id) {
        Question question = this.getById(id);
        if (question != null && question.getIsUsed() == 1) {
            throw new RuntimeException("题目已被试卷使用，不允许删除");
        }
        return this.removeById(id);
    }

    @Override
    public List<Question> getQuestionsByPaperId(Long paperId) {
        return baseMapper.selectQuestionsWithPaperScore(paperId);
    }

    @Override
    public List<Question> getUnusedQuestions() {
        return this.list(new LambdaQueryWrapper<Question>()
                .eq(Question::getIsUsed, 0)
                .orderByDesc(Question::getCreateTime));
    }
}

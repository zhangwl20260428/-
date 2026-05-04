package com.kaoshi.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.ExamPaper;
import com.kaoshi.entity.ExamPaperQuestion;
import com.kaoshi.entity.Question;
import com.kaoshi.mapper.ExamPaperMapper;
import com.kaoshi.mapper.ExamPaperQuestionMapper;
import com.kaoshi.mapper.QuestionMapper;
import com.kaoshi.service.ExamPaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class ExamPaperServiceImpl extends ServiceImpl<ExamPaperMapper, ExamPaper> implements ExamPaperService {

    @Autowired
    private ExamPaperQuestionMapper paperQuestionMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public PageResult<ExamPaper> pagePaper(Page<ExamPaper> page, String paperName, Integer status) {
        LambdaQueryWrapper<ExamPaper> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(paperName)) {
            wrapper.like(ExamPaper::getPaperName, paperName);
        }
        if (status != null) {
            wrapper.eq(ExamPaper::getStatus, status);
        }
        wrapper.orderByDesc(ExamPaper::getCreateTime);

        Page<ExamPaper> resultPage = this.page(page, wrapper);
        return new PageResult<>(resultPage.getRecords(), resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    @Override
    public ExamPaper getPaperDetail(Long id) {
        ExamPaper paper = this.getById(id);
        if (paper != null) {
            List<ExamPaperQuestion> paperQuestions = paperQuestionMapper.selectByPaperId(id);
            paper.setPaperQuestions(paperQuestions);

            List<Question> questions = questionMapper.selectQuestionsWithPaperScore(id);
            paper.setQuestions(questions);
        }
        return paper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addPaper(ExamPaper paper) {
        if (paper.getTotalScore() == null || paper.getTotalScore() <= 0) {
            throw new RuntimeException("试卷总分必须大于0");
        }
        if (paper.getDuration() == null || paper.getDuration() <= 0) {
            throw new RuntimeException("考试时长必须大于0");
        }

        paper.setStatus(0);
        boolean success = this.save(paper);

        if (success && paper.getPaperQuestions() != null && !paper.getPaperQuestions().isEmpty()) {
            savePaperQuestions(paper.getId(), paper.getPaperQuestions(), paper.getTotalScore());
        }

        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePaper(ExamPaper paper) {
        ExamPaper existing = this.getById(paper.getId());
        if (existing == null) {
            throw new RuntimeException("试卷不存在");
        }
        if (existing.getStatus() == 1) {
            throw new RuntimeException("试卷已发布，不允许修改");
        }

        paperQuestionMapper.deleteByPaperId(paper.getId());

        List<ExamPaperQuestion> oldPaperQuestions = paperQuestionMapper.selectByPaperId(paper.getId());
        for (ExamPaperQuestion pq : oldPaperQuestions) {
            Question question = questionMapper.selectById(pq.getQuestionId());
            if (question != null) {
                question.setIsUsed(0);
                questionMapper.updateById(question);
            }
        }

        boolean success = this.updateById(paper);

        if (success && paper.getPaperQuestions() != null) {
            savePaperQuestions(paper.getId(), paper.getPaperQuestions(), paper.getTotalScore());
        }

        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePaper(Long id) {
        ExamPaper paper = this.getById(id);
        if (paper == null) {
            throw new RuntimeException("试卷不存在");
        }
        if (paper.getStatus() == 1) {
            throw new RuntimeException("试卷已发布，不允许删除");
        }

        List<ExamPaperQuestion> paperQuestions = paperQuestionMapper.selectByPaperId(id);
        for (ExamPaperQuestion pq : paperQuestions) {
            Question question = questionMapper.selectById(pq.getQuestionId());
            if (question != null) {
                question.setIsUsed(0);
                questionMapper.updateById(question);
            }
        }

        paperQuestionMapper.deleteByPaperId(id);
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publishPaper(Long id) {
        ExamPaper paper = this.getById(id);
        if (paper == null) {
            throw new RuntimeException("试卷不存在");
        }
        if (paper.getStatus() == 1) {
            return true;
        }

        List<ExamPaperQuestion> paperQuestions = paperQuestionMapper.selectByPaperId(id);
        if (paperQuestions.isEmpty()) {
            throw new RuntimeException("试卷没有题目，不能发布");
        }

        int totalScore = paperQuestions.stream()
                .mapToInt(ExamPaperQuestion::getQuestionScore)
                .sum();

        if (totalScore != paper.getTotalScore()) {
            throw new RuntimeException("题目总分(" + totalScore + "分)与试卷设置分数(" + paper.getTotalScore() + "分)不匹配，请检查题目设置");
        }

        paper.setStatus(1);
        return this.updateById(paper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unpublishPaper(Long id) {
        ExamPaper paper = this.getById(id);
        if (paper == null) {
            throw new RuntimeException("试卷不存在");
        }
        paper.setStatus(0);
        return this.updateById(paper);
    }

    @Override
    public List<ExamPaper> listPublishedPapers() {
        return this.list(new LambdaQueryWrapper<ExamPaper>()
                .eq(ExamPaper::getStatus, 1)
                .orderByDesc(ExamPaper::getCreateTime));
    }

    private void savePaperQuestions(Long paperId, List<ExamPaperQuestion> paperQuestions, Integer totalScoreSetting) {
        if (paperQuestions == null || paperQuestions.isEmpty()) {
            return;
        }

        int totalScore = 0;
        List<ExamPaperQuestion> listToSave = new ArrayList<>();

        for (int i = 0; i < paperQuestions.size(); i++) {
            ExamPaperQuestion pq = paperQuestions.get(i);
            Question question = questionMapper.selectById(pq.getQuestionId());
            if (question == null) {
                throw new RuntimeException("题目不存在: " + pq.getQuestionId());
            }

            int questionScore = (pq.getQuestionScore() != null) ? pq.getQuestionScore() : question.getScore();
            totalScore += questionScore;

            ExamPaperQuestion newPq = new ExamPaperQuestion();
            newPq.setPaperId(paperId);
            newPq.setQuestionId(pq.getQuestionId());
            newPq.setSort(i + 1);
            newPq.setQuestionScore(questionScore);
            listToSave.add(newPq);

            question.setIsUsed(1);
            questionMapper.updateById(question);
        }

        if (totalScore != totalScoreSetting) {
            throw new RuntimeException("题目总分(" + totalScore + "分)与试卷设置分数(" + totalScoreSetting + "分)不匹配，请调整题目或分数");
        }

        if (!listToSave.isEmpty()) {
            paperQuestionMapper.batchInsert(listToSave);
        }
    }
}

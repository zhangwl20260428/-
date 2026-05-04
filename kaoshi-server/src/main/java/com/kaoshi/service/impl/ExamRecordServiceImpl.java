package com.kaoshi.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.*;
import com.kaoshi.mapper.*;
import com.kaoshi.service.ExamRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExamRecordServiceImpl extends ServiceImpl<ExamRecordMapper, ExamRecord> implements ExamRecordService {

    @Autowired
    private ExamPaperMapper examPaperMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private ExamPaperQuestionMapper paperQuestionMapper;

    @Autowired
    private ExamAnswerMapper examAnswerMapper;

    @Override
    public PageResult<ExamRecord> pageRecord(Page<ExamRecord> page, Long userId) {
        List<ExamRecord> records;
        if (userId == null) {
            records = baseMapper.selectAllWithDetail();
        } else {
            records = baseMapper.selectByUserId(userId);
        }

        int total = records.size();
        int start = (int) ((page.getCurrent() - 1) * page.getSize());
        int end = (int) Math.min(start + page.getSize(), total);
        List<ExamRecord> pageRecords = records.subList(start, end);

        return new PageResult<>(pageRecords, (long) total, page.getSize(), page.getCurrent());
    }

    @Override
    public ExamRecord getRecordDetail(Long id) {
        ExamRecord record = baseMapper.selectDetailById(id);
        if (record != null) {
            List<ExamAnswer> answers = examAnswerMapper.selectByRecordIdWithQuestion(id);
            record.setAnswers(answers);
        }
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamRecord startExam(Long paperId, Long userId) {
        ExamPaper paper = examPaperMapper.selectById(paperId);
        if (paper == null) {
            throw new RuntimeException("试卷不存在");
        }
        if (paper.getStatus() != 1) {
            throw new RuntimeException("试卷未发布，不能参加考试");
        }

        ExamRecord existingRecord = this.getOne(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getPaperId, paperId)
                .eq(ExamRecord::getUserId, userId));

        if (existingRecord != null) {
            if (existingRecord.getStatus() == 1) {
                return existingRecord;
            }
            if (existingRecord.getStatus() >= 2) {
                throw new RuntimeException("您已参加过该考试");
            }
        }

        ExamRecord record = new ExamRecord();
        record.setPaperId(paperId);
        record.setUserId(userId);
        record.setStartTime(LocalDateTime.now());
        record.setStatus(1);
        this.save(record);

        List<Question> questions = questionMapper.selectQuestionsByPaperId(paperId);
        List<ExamPaperQuestion> paperQuestions = paperQuestionMapper.selectByPaperId(paperId);

        Map<Long, Integer> scoreMap = new HashMap<>();
        for (ExamPaperQuestion pq : paperQuestions) {
            scoreMap.put(pq.getQuestionId(), pq.getQuestionScore());
        }

        for (Question question : questions) {
            ExamAnswer answer = new ExamAnswer();
            answer.setRecordId(record.getId());
            answer.setQuestionId(question.getId());
            answer.setCorrectAnswer(question.getAnswer());
            answer.setScore(0);
            answer.setIsCorrect(0);
            answer.setIsMarked("FILL".equals(question.getQuestionType()) ? 0 : 1);
            examAnswerMapper.insert(answer);
        }

        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitExam(Long recordId, List<ExamAnswer> answers) {
        ExamRecord record = this.getById(recordId);
        if (record == null) {
            throw new RuntimeException("考试记录不存在");
        }
        if (record.getStatus() >= 2) {
            throw new RuntimeException("考试已提交");
        }

        List<ExamAnswer> existingAnswers = examAnswerMapper.selectByRecordId(recordId);
        Map<Long, ExamAnswer> answerMap = new HashMap<>();
        for (ExamAnswer ea : existingAnswers) {
            answerMap.put(ea.getQuestionId(), ea);
        }

        int totalScore = 0;
        List<ExamPaperQuestion> paperQuestions = paperQuestionMapper.selectByPaperId(record.getPaperId());
        Map<Long, Integer> scoreMap = new HashMap<>();
        for (ExamPaperQuestion pq : paperQuestions) {
            scoreMap.put(pq.getQuestionId(), pq.getQuestionScore());
        }

        Map<Long, String> userAnswerMap = new HashMap<>();
        for (ExamAnswer answer : answers) {
            userAnswerMap.put(answer.getQuestionId(), answer.getUserAnswer());
        }

        for (ExamAnswer ea : existingAnswers) {
            String userAnswer = userAnswerMap.get(ea.getQuestionId());
            if (userAnswer == null) {
                userAnswer = "";
            }

            ea.setUserAnswer(userAnswer);

            Question question = questionMapper.selectById(ea.getQuestionId());
            String questionType = question.getQuestionType();
            Integer questionScore = scoreMap.getOrDefault(ea.getQuestionId(), question.getScore());

            if ("FILL".equals(questionType)) {
                ea.setIsMarked(0);
                ea.setIsCorrect(0);
                ea.setScore(0);
            } else {
                boolean correct = checkAnswer(questionType, userAnswer, ea.getCorrectAnswer());
                ea.setIsCorrect(correct ? 1 : 0);
                ea.setIsMarked(1);
                ea.setScore(correct ? questionScore : 0);
                if (correct) {
                    totalScore += questionScore;
                }
            }

            examAnswerMapper.updateById(ea);
        }

        record.setEndTime(LocalDateTime.now());
        record.setStatus(2);
        record.setTotalScore(totalScore);

        if (record.getStartTime() != null) {
            long seconds = Duration.between(record.getStartTime(), record.getEndTime()).getSeconds();
            record.setTotalTime((int) seconds);
        }

        return this.updateById(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markExam(Long recordId, List<ExamAnswer> markedAnswers) {
        ExamRecord record = this.getById(recordId);
        if (record == null) {
            throw new RuntimeException("考试记录不存在");
        }
        if (record.getStatus() == 3) {
            throw new RuntimeException("试卷已批改");
        }
        if (record.getStatus() != 2) {
            throw new RuntimeException("考试未提交，不能批改");
        }

        List<ExamAnswer> existingAnswers = examAnswerMapper.selectByRecordId(recordId);
        Map<Long, ExamAnswer> answerMap = new HashMap<>();
        for (ExamAnswer ea : existingAnswers) {
            answerMap.put(ea.getQuestionId(), ea);
        }

        int totalScore = record.getTotalScore() != null ? record.getTotalScore() : 0;

        for (ExamAnswer marked : markedAnswers) {
            ExamAnswer ea = answerMap.get(marked.getQuestionId());
            if (ea != null) {
                if (marked.getScore() != null) {
                    totalScore = totalScore - ea.getScore() + marked.getScore();
                    ea.setScore(marked.getScore());
                }
                ea.setIsMarked(1);
                if (marked.getIsCorrect() != null) {
                    ea.setIsCorrect(marked.getIsCorrect());
                }
                examAnswerMapper.updateById(ea);
            }
        }

        record.setStatus(3);
        record.setTotalScore(totalScore);

        return this.updateById(record);
    }

    @Override
    public List<ExamRecord> getRecordsByUserId(Long userId) {
        return baseMapper.selectByUserId(userId);
    }

    @Override
    public List<ExamRecord> getAllRecords() {
        return baseMapper.selectAllWithDetail();
    }

    private boolean checkAnswer(String questionType, String userAnswer, String correctAnswer) {
        if (userAnswer == null || correctAnswer == null) {
            return false;
        }

        switch (questionType) {
            case "SINGLE":
            case "JUDGE":
                return userAnswer.trim().equals(correctAnswer.trim());
            case "MULTIPLE":
                try {
                    JSONArray userArr = JSON.parseArray(userAnswer);
                    JSONArray correctArr = JSON.parseArray(correctAnswer);

                    if (userArr.size() != correctArr.size()) {
                        return false;
                    }

                    List<String> userList = new ArrayList<>();
                    List<String> correctList = new ArrayList<>();

                    for (int i = 0; i < userArr.size(); i++) {
                        userList.add(userArr.getString(i).trim().toUpperCase());
                        correctList.add(correctArr.getString(i).trim().toUpperCase());
                    }

                    userList.sort(String::compareTo);
                    correctList.sort(String::compareTo);

                    return userList.equals(correctList);
                } catch (Exception e) {
                    return userAnswer.trim().equals(correctAnswer.trim());
                }
            case "FILL":
                return false;
            default:
                return false;
        }
    }
}

package com.kaoshi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kaoshi.common.PageResult;
import com.kaoshi.common.Result;
import com.kaoshi.entity.Question;
import com.kaoshi.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/question")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('paper:question:query')")
    public Result<PageResult<Question>> list(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false) String keyword) {
        Page<Question> page = new Page<>(current, size);
        PageResult<Question> result = questionService.pageQuestion(page, questionType, keyword);
        return Result.success(result);
    }

    @GetMapping("/unused")
    @PreAuthorize("hasAuthority('paper:question:query')")
    public Result<List<Question>> listUnused() {
        return Result.success(questionService.getUnusedQuestions());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('paper:question:query')")
    public Result<Question> getById(@PathVariable Long id) {
        return Result.success(questionService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('paper:question:add')")
    public Result<Void> add(@RequestBody Question question) {
        questionService.addQuestion(question);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('paper:question:edit')")
    public Result<Void> update(@RequestBody Question question) {
        questionService.updateQuestion(question);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('paper:question:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success();
    }

    @GetMapping("/paper/{paperId}")
    public Result<List<Question>> getByPaperId(@PathVariable Long paperId) {
        return Result.success(questionService.getQuestionsByPaperId(paperId));
    }
}

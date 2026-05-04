package com.kaoshi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kaoshi.common.PageResult;
import com.kaoshi.common.Result;
import com.kaoshi.entity.ExamAnswer;
import com.kaoshi.entity.ExamRecord;
import com.kaoshi.security.LoginUser;
import com.kaoshi.service.ExamRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exam")
public class ExamRecordController {

    @Autowired
    private ExamRecordService examRecordService;

    @GetMapping("/paper/list")
    @PreAuthorize("hasAuthority('exam:paper:query')")
    public Result<PageResult<ExamRecord>> listMyExam(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = null;
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            userId = ((LoginUser) authentication.getPrincipal()).getUserId();
        }

        Page<ExamRecord> page = new Page<>(current, size);
        PageResult<ExamRecord> result = examRecordService.pageRecord(page, userId);
        return Result.success(result);
    }

    @GetMapping("/result/list")
    @PreAuthorize("hasAuthority('exam:result:query')")
    public Result<PageResult<ExamRecord>> listAll(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        Page<ExamRecord> page = new Page<>(current, size);
        PageResult<ExamRecord> result = examRecordService.pageRecord(page, null);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('exam:result:detail')")
    public Result<ExamRecord> getById(@PathVariable Long id) {
        return Result.success(examRecordService.getRecordDetail(id));
    }

    @PostMapping("/start/{paperId}")
    @PreAuthorize("hasAuthority('exam:paper:start')")
    public Result<ExamRecord> startExam(@PathVariable Long paperId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = null;
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            userId = ((LoginUser) authentication.getPrincipal()).getUserId();
        }
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        ExamRecord record = examRecordService.startExam(paperId, userId);
        return Result.success(record);
    }

    @PostMapping("/submit")
    @PreAuthorize("hasAuthority('exam:paper:submit')")
    public Result<Void> submitExam(@RequestBody Map<String, Object> params) {
        Long recordId = Long.valueOf(params.get("recordId").toString());
        @SuppressWarnings("unchecked")
        List<ExamAnswer> answers = (List<ExamAnswer>) params.get("answers");
        examRecordService.submitExam(recordId, answers);
        return Result.success();
    }

    @PostMapping("/mark")
    @PreAuthorize("hasAuthority('exam:result:mark')")
    public Result<Void> markExam(@RequestBody Map<String, Object> params) {
        Long recordId = Long.valueOf(params.get("recordId").toString());
        @SuppressWarnings("unchecked")
        List<ExamAnswer> markedAnswers = (List<ExamAnswer>) params.get("markedAnswers");
        examRecordService.markExam(recordId, markedAnswers);
        return Result.success();
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('exam:result:query')")
    public Result<List<ExamRecord>> getMyRecords() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = null;
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            userId = ((LoginUser) authentication.getPrincipal()).getUserId();
        }
        if (userId == null) {
            return Result.success();
        }
        return Result.success(examRecordService.getRecordsByUserId(userId));
    }
}

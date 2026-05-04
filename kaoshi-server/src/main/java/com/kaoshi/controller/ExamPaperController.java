package com.kaoshi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kaoshi.common.PageResult;
import com.kaoshi.common.Result;
import com.kaoshi.entity.ExamPaper;
import com.kaoshi.service.ExamPaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/paper")
public class ExamPaperController {

    @Autowired
    private ExamPaperService examPaperService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('paper:manage:query')")
    public Result<PageResult<ExamPaper>> list(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String paperName,
            @RequestParam(required = false) Integer status) {
        Page<ExamPaper> page = new Page<>(current, size);
        PageResult<ExamPaper> result = examPaperService.pagePaper(page, paperName, status);
        return Result.success(result);
    }

    @GetMapping("/published")
    @PreAuthorize("hasAuthority('exam:paper:query')")
    public Result<List<ExamPaper>> listPublished() {
        return Result.success(examPaperService.listPublishedPapers());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('paper:manage:query')")
    public Result<ExamPaper> getById(@PathVariable Long id) {
        return Result.success(examPaperService.getPaperDetail(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('paper:manage:add')")
    public Result<Void> add(@RequestBody ExamPaper paper) {
        examPaperService.addPaper(paper);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('paper:manage:edit')")
    public Result<Void> update(@RequestBody ExamPaper paper) {
        examPaperService.updatePaper(paper);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('paper:manage:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        examPaperService.deletePaper(id);
        return Result.success();
    }

    @PutMapping("/publish/{id}")
    @PreAuthorize("hasAuthority('paper:manage:publish')")
    public Result<Void> publish(@PathVariable Long id) {
        examPaperService.publishPaper(id);
        return Result.success();
    }

    @PutMapping("/unpublish/{id}")
    @PreAuthorize("hasAuthority('paper:manage:publish')")
    public Result<Void> unpublish(@PathVariable Long id) {
        examPaperService.unpublishPaper(id);
        return Result.success();
    }
}

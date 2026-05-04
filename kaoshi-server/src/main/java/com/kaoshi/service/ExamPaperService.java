package com.kaoshi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.ExamPaper;

import java.util.List;

public interface ExamPaperService extends IService<ExamPaper> {

    PageResult<ExamPaper> pagePaper(Page<ExamPaper> page, String paperName, Integer status);

    ExamPaper getPaperDetail(Long id);

    boolean addPaper(ExamPaper paper);

    boolean updatePaper(ExamPaper paper);

    boolean deletePaper(Long id);

    boolean publishPaper(Long id);

    boolean unpublishPaper(Long id);

    List<ExamPaper> listPublishedPapers();
}

package com.kaoshi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.kaoshi.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_paper")
public class ExamPaper extends BaseEntity {

    private String paperName;
    private Integer totalScore;
    private Integer duration;
    private Integer status;
    private String description;

    @TableField(exist = false)
    private List<Question> questions;

    @TableField(exist = false)
    private List<ExamPaperQuestion> paperQuestions;
}

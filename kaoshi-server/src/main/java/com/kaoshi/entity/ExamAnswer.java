package com.kaoshi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.kaoshi.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_answer")
public class ExamAnswer extends BaseEntity {

    private Long recordId;
    private Long questionId;
    private String userAnswer;
    private String correctAnswer;
    private Integer score;
    private Integer isCorrect;
    private Integer isMarked;

    @TableField(exist = false)
    private Question question;
}

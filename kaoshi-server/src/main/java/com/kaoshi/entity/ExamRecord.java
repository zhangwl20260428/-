package com.kaoshi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.kaoshi.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_record")
public class ExamRecord extends BaseEntity {

    private Long paperId;
    private Long userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalScore;
    private Integer totalTime;
    private Integer status;

    @TableField(exist = false)
    private String paperName;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private Integer totalScoreSetting;

    @TableField(exist = false)
    private List<ExamAnswer> answers;
}

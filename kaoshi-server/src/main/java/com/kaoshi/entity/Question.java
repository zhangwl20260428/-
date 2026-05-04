package com.kaoshi.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.kaoshi.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("question")
public class Question extends BaseEntity {

    private String questionType;
    private String questionText;
    private String options;
    private String answer;
    private String analysis;
    private Integer score;
    private Integer isUsed;
}

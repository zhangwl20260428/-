package com.kaoshi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kaoshi.entity.ExamAnswer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ExamAnswerMapper extends BaseMapper<ExamAnswer> {

    @Select("SELECT ea.* FROM exam_answer ea " +
            "WHERE ea.record_id = #{recordId} " +
            "ORDER BY ea.id")
    List<ExamAnswer> selectByRecordId(Long recordId);

    @Select("SELECT ea.*, q.question_text, q.question_type, q.options, q.analysis " +
            "FROM exam_answer ea " +
            "INNER JOIN question q ON ea.question_id = q.id " +
            "WHERE ea.record_id = #{recordId} " +
            "ORDER BY ea.id")
    List<ExamAnswer> selectByRecordIdWithQuestion(Long recordId);
}

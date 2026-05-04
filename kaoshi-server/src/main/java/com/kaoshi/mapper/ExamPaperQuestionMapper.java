package com.kaoshi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kaoshi.entity.ExamPaperQuestion;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ExamPaperQuestionMapper extends BaseMapper<ExamPaperQuestion> {

    @Delete("DELETE FROM exam_paper_question WHERE paper_id = #{paperId}")
    int deleteByPaperId(@Param("paperId") Long paperId);

    @Select("SELECT * FROM exam_paper_question WHERE paper_id = #{paperId} ORDER BY sort")
    List<ExamPaperQuestion> selectByPaperId(@Param("paperId") Long paperId);

    @Insert("<script>" +
            "INSERT INTO exam_paper_question (paper_id, question_id, sort, question_score) VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.paperId}, #{item.questionId}, #{item.sort}, #{item.questionScore})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("list") List<ExamPaperQuestion> list);
}

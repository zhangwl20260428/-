package com.kaoshi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kaoshi.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    @Select("SELECT q.* FROM question q " +
            "INNER JOIN exam_paper_question pq ON q.id = pq.question_id " +
            "WHERE pq.paper_id = #{paperId} " +
            "ORDER BY pq.sort")
    List<Question> selectQuestionsByPaperId(Long paperId);

    @Select("SELECT q.*, pq.question_score as score FROM question q " +
            "INNER JOIN exam_paper_question pq ON q.id = pq.question_id " +
            "WHERE pq.paper_id = #{paperId} " +
            "ORDER BY pq.sort")
    List<Question> selectQuestionsWithPaperScore(Long paperId);
}

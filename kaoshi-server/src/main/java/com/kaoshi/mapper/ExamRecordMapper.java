package com.kaoshi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kaoshi.entity.ExamRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ExamRecordMapper extends BaseMapper<ExamRecord> {

    @Select("SELECT er.*, ep.paper_name, u.username, ep.total_score as total_score_setting " +
            "FROM exam_record er " +
            "INNER JOIN exam_paper ep ON er.paper_id = ep.id " +
            "INNER JOIN sys_user u ON er.user_id = u.id " +
            "ORDER BY er.create_time DESC")
    List<ExamRecord> selectAllWithDetail();

    @Select("SELECT er.*, ep.paper_name, u.username, ep.total_score as total_score_setting " +
            "FROM exam_record er " +
            "INNER JOIN exam_paper ep ON er.paper_id = ep.id " +
            "INNER JOIN sys_user u ON er.user_id = u.id " +
            "WHERE er.user_id = #{userId} " +
            "ORDER BY er.create_time DESC")
    List<ExamRecord> selectByUserId(Long userId);

    @Select("SELECT er.*, ep.paper_name, u.username, ep.total_score as total_score_setting " +
            "FROM exam_record er " +
            "INNER JOIN exam_paper ep ON er.paper_id = ep.id " +
            "INNER JOIN sys_user u ON er.user_id = u.id " +
            "WHERE er.id = #{id}")
    ExamRecord selectDetailById(Long id);
}

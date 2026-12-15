package com.example.ortho.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ortho.dto.TrendPoint;
import com.example.ortho.entity.TrainingRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TrainingRecordMapper extends BaseMapper<TrainingRecord> {

    /** 最近 n 次 VAS 评分，用于疼痛预警规则（参数化查询） */
    @Select("SELECT vas_score FROM training_record WHERE patient_id = #{patientId} " +
            "ORDER BY record_date DESC, id DESC LIMIT #{limit}")
    List<BigDecimal> selectLastVasScores(@Param("patientId") Long patientId,
                                         @Param("limit") int limit);

    /** 看板趋势：按日聚合记录数、平均疼痛评分、平均活动角度 */
    @Select("SELECT record_date AS date, COUNT(*) AS cnt, " +
            "COALESCE(AVG(vas_score),0) AS avg_vas, COALESCE(AVG(angle),0) AS avg_angle " +
            "FROM training_record WHERE record_date >= #{start} " +
            "GROUP BY record_date ORDER BY record_date")
    List<TrendPoint> selectDailyStats(@Param("start") LocalDate start);
}

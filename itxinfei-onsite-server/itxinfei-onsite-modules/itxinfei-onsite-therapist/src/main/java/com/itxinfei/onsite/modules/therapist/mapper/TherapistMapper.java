/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师 Mapper。
 */
package com.itxinfei.onsite.modules.therapist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 技师 Mapper。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface TherapistMapper extends BaseMapper<Therapist> {

    /**
     * 增量更新综合评分（08 §2.8 评价提交联动；TherapistApi.updateRating 委托）。
     *
     * <p>原子增量平均：grade_score = (grade_score × rating_count + overallRating) / (rating_count + 1)，
     * rating_count += 1；单 SQL 承载，避免并发读改写丢失。
     * rating_count 初始 0（V1 DDL DEFAULT 0），首评 (0 + r) / 1 = r，无除零风险；
     * ROUND(..., 2) 对齐 DECIMAL(3,2) 精度。
     *
     * @param therapistId   技师 ID
     * @param overallRating 本次总体评分 1-5
     * @return 受影响行数（1=成功，0=技师不存在）
     */
    @Update("UPDATE therapist SET grade_score = ROUND((grade_score * rating_count + #{overallRating}) / (rating_count + 1), 2), rating_count = rating_count + 1 WHERE id = #{therapistId}")
    int updateRating(@Param("therapistId") Long therapistId, @Param("overallRating") int overallRating);
}
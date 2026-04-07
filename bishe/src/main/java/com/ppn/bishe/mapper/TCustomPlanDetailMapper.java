package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.TCustomPlanDetail;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TCustomPlanDetailMapper extends BaseMapper<TCustomPlanDetail> {
    int deleteByPrimaryKey(Integer detailId);

    int insert(TCustomPlanDetail record);

    int insertSelective(TCustomPlanDetail record);

    TCustomPlanDetail selectByPrimaryKey(Integer detailId);

    int updateByPrimaryKeySelective(TCustomPlanDetail record);

    int updateByPrimaryKey(TCustomPlanDetail record);

    /**
     * 批量插入方案明细
     * @param details 明细列表
     */
    @Insert("<script>" +
            "INSERT INTO t_custom_plan_detail " +
            "(plan_id, day_num, time_period, scenic_id, hotel_id, food_id, content, cost) " +
            "VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.planId}, #{item.dayNum}, #{item.timePeriod}, #{item.scenicId}, #{item.hotelId}, #{item.foodId}, #{item.content}, #{item.cost})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("list") List<TCustomPlanDetail> details);

}
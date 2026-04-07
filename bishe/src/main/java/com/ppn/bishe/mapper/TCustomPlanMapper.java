package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.TCustomPlan;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Repository
@Mapper
public interface TCustomPlanMapper extends BaseMapper<TCustomPlan> {
    int deleteByPrimaryKey(Integer planId);

    int insert(TCustomPlan record);

    int insertSelective(TCustomPlan record);

    TCustomPlan selectByPrimaryKey(Integer planId);

    int updateByPrimaryKeySelective(TCustomPlan record);

    int updateByPrimaryKey(TCustomPlan record);

    @Delete("delete from t_custom_plan where require_id = #{id}")
    void deleteByRequireId(@Param("id") Integer id);
}
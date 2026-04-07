package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.TFood;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
@Mapper
public interface TFoodMapper extends BaseMapper<TFood> {
    int deleteByPrimaryKey(Integer foodId);

    int insert(TFood record);

    int insertSelective(TFood record);

    TFood selectByPrimaryKey(Integer foodId);

    int updateByPrimaryKeySelective(TFood record);

    int updateByPrimaryKey(TFood record);

    List<TFood> getFoodList(@Param("offset") Integer offset,
                            @Param("pageSize") Integer pageSize,
                            @Param("key") String key);

    Long countFoodList(@Param("key") String key);

    /**
     * 按地域关键词+预算筛选美食（优先高推荐等级）
     * @param region 地域关键词（如“三亚”）
     * @param maxPrice 单次最大餐饮预算
     * @param limit 最多返回数量
     * @return 匹配的美食列表
     */
    List<TFood> selectByRegionAndBudget(
            @Param("region") String region,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("limit") Integer limit
    );
}
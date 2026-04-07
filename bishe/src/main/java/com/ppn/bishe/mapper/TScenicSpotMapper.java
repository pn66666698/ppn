package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.TScenicSpot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * @auth 潘
 * com.ppn.bishe.mapper,
 * 30925
 * 2025/10/12
 */
@Mapper
public interface TScenicSpotMapper extends BaseMapper<TScenicSpot> {
    Long countScenicSpot(@Param("key") String key);

    List<TScenicSpot> listScenicSpot(@Param("offset") Integer offset,
                                     @Param("pageSize") Integer pageSize,
                                     @Param("key") String key);

    /**
     * 按ID列表+预算筛选景点
     * @param scenicIds 景点ID列表
     * @param maxPrice 最大门票预算
     * @param limit 最多返回数量
     * @return 匹配的景点列表
     */
    List<TScenicSpot> selectByIdsAndBudget(
            @Param("scenicIds") List<Integer> scenicIds,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("limit") Integer limit
    );
}
package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.dto.NewB;
import com.ppn.bishe.entity.TTravelRoute;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TTravelRouteMapper extends BaseMapper<TTravelRoute> {
    int deleteByPrimaryKey(Integer routeId);

    int insert(TTravelRoute record);

    int insertSelective(TTravelRoute record);

    TTravelRoute selectByPrimaryKey(Integer routeId);

    int updateByPrimaryKeySelective(TTravelRoute record);

    int updateByPrimaryKey(TTravelRoute record);

    Long countByCondition(@Param("key") String key);

    List<TTravelRoute> selectByPage(@Param("offset") Integer offset,
                                    @Param("pageSize") Integer pageSize,
                                    @Param("key") String key);

    /**
     * 旅游商家查询自己的路线（分页+关键词）
     * @param offset 偏移量 (pageNum-1)*pageSize
     * @param pageSize 每页条数
     * @param key 搜索关键词（匹配路线名、出发地、目的地）
     * @param sellerId 商家ID（当前商家的merchant_id）
     * @return 商家自己的路线列表
     */
    List<TTravelRoute> selectMerchantRoutePage(
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize,
            @Param("key") String key,
            @Param("sellerId") Integer sellerId
    );

    /**
     * 旅游商家查询自己路线的总条数（用于分页计算）
     * @param key 搜索关键词
     * @param sellerId 商家ID
     * @return 符合条件的总条数
     */
    Long selectMerchantRouteTotal(
            @Param("key") String key,
            @Param("sellerId") Integer sellerId
    );

    @Select("select route_id,route_name from t_travel_route limit #{offset},#{pageSize}")
    List<NewB> queryPage(Integer offset, Integer pageSize);

    @Select("select count(*) from t_travel_route")
    Long count();
}
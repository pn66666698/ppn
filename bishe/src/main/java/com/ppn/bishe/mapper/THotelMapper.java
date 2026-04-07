package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.dto.NewA;
import com.ppn.bishe.entity.THotel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
@Mapper
public interface THotelMapper extends BaseMapper<THotel> {
    int deleteByPrimaryKey(Integer hotelId);

    int insert(THotel record);

    int insertSelective(THotel record);

    THotel selectByPrimaryKey(Integer hotelId);

    int updateByPrimaryKeySelective(THotel record);

    int updateByPrimaryKey(THotel record);

    /**
     * 根据条件查询酒店总数
     * @param key 搜索关键词（酒店名称/地址）
     * @return 符合条件的酒店总数
     */
    Long countByCondition(@Param("key") String key);

    /**
     * 分页查询酒店列表
     * @param offset 偏移量（从第几条开始查）
     * @param pageSize 每页条数
     * @param key 搜索关键词（酒店名称/地址）
     * @return 分页酒店列表
     */
    List<THotel> selectByPage(
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize,
            @Param("key") String key
    );

    // 新增：查询酒店关联的未完成订单数量（to_pay/paid状态）
    Integer countUnfinishedOrdersByHotelId(@Param("hotelId") Integer hotelId);

    /**
     * 按地域关键词+预算筛选酒店（优先高星级）
     * @param region 地域关键词（如“三亚”）
     * @param maxPrice 每日最大住宿预算
     * @return 匹配的酒店（null=无匹配）
     */
    THotel selectByRegionAndBudget(
            @Param("region") String region,
            @Param("maxPrice") BigDecimal maxPrice
    );

    List<THotel> selectByMerchantId(@Param("merchantId") Integer merchantId,
                                    @Param("offset") Integer offset,
                                    @Param("pageSize") Integer pageSize,
                                    @Param("key") String key);

    Long countByMerchantId(@Param("merchantId") Integer merchantId,
                           @Param("key") String key);

    @Select("select hotel_id,hotel_name from t_hotel where status = 1 limit #{offset},#{pageSize}")
    List<NewA> page(Integer offset, Integer pageSize);

    @Select("select count(*) from t_hotel where status = 1")
    Long count();
}
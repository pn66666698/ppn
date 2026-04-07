package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.dto.HotelOrderDTO;
import com.ppn.bishe.entity.THotelOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface THotelOrderMapper extends BaseMapper<THotelOrder> {
    int deleteByPrimaryKey(Integer orderId);


    int insertSelective(THotelOrder record);

    THotelOrder selectByPrimaryKey(Integer orderId);

    int updateByPrimaryKeySelective(THotelOrder record);

    int updateByPrimaryKey(THotelOrder record);

    /**
     * 按条件统计订单总数
     * @param userId 用户ID（数据权限过滤）
     * @param key 搜索关键词
     * @return 符合条件的订单总数
     */
    Long countToPayCondition(@Param("userId") Integer userId, @Param("key") String key);

    /**
     * 分页查询订单列表
     * @param userId 用户ID（数据权限过滤）
     * @param offset 分页偏移量 (pageNum-1)*pageSize
     * @param pageSize 每页条数
     * @param key 搜索关键词
     * @return 订单DTO列表
     */
    List<HotelOrderDTO> selectToPayByPage(
            @Param("userId") Integer userId,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize,
            @Param("key") String key);


    Long countToGoCondition(@Param("userId") Integer userId, @Param("key") String key);

    List<HotelOrderDTO> selectToGoByPage( @Param("userId") Integer userId,
                                          @Param("offset") Integer offset,
                                          @Param("pageSize") Integer pageSize,
                                          @Param("key") String key);

    Long countAllCondition(@Param("userId") Integer userId, @Param("key") String key);

    List<HotelOrderDTO> selectAllPage( @Param("userId") Integer userId,
                                       @Param("offset") Integer offset,
                                       @Param("pageSize") Integer pageSize,
                                       @Param("key") String key);
}
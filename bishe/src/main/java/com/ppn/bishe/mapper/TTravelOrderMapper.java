package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.dto.TravelOrderDetailDTO;
import com.ppn.bishe.dto.TravelOrderListDTO;
import com.ppn.bishe.entity.TTravelOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TTravelOrderMapper extends BaseMapper<TTravelOrder> {
    int deleteByPrimaryKey(Integer orderId);

    int insert(TTravelOrder record);

    int insertSelective(TTravelOrder record);

    TTravelOrder selectByPrimaryKey(Integer orderId);

    int updateByPrimaryKeySelective(TTravelOrder record);

    int updateByPrimaryKey(TTravelOrder record);

    /**
     * 分页查询当前用户的旅游订单
     * @param userId 当前登录用户ID（数据权限过滤）
     * @param key 搜索关键词（订单号/线路名称/联系人姓名）
     * @param offset 分页偏移量 = (pageNum-1)*pageSize
     * @param pageSize 每页条数
     */
    List<TravelOrderListDTO> selectUserTravelToPayOrderPage(
            @Param("userId") Integer userId,
            @Param("key") String key,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize
    );

    /**
     * 统计当前用户的旅游订单总数
     */
    Long countUserTraveToPaylOrder(
            @Param("userId") Integer userId,
            @Param("key") String key
    );

    /**
     * 查询当前用户的旅游订单详情（关联线路信息）
     * @param orderId 订单ID
     * @param userId 当前用户ID（防止越权查询）
     */
    TravelOrderDetailDTO selectTravelOrderDetail(
            @Param("orderId") Integer orderId,
            @Param("userId") Integer userId
    );


    List<TravelOrderListDTO> selectUserTravelPaidOrderPage( @Param("userId") Integer userId,
                                                            @Param("key") String key,
                                                            @Param("offset") Integer offset,
                                                            @Param("pageSize") Integer pageSize);

    Long countUserTravePaidlOrder(@Param("userId") Integer userId,
                                  @Param("key") String key);

    List<TravelOrderListDTO> selectUserTravelAllOrderPage(@Param("userId") Integer userId,
                                                          @Param("key") String key,
                                                          @Param("offset") Integer offset,
                                                          @Param("pageSize") Integer pageSize);

    Long countUserTraveAlllOrder(@Param("userId") Integer userId,
                                 @Param("key") String key);
}
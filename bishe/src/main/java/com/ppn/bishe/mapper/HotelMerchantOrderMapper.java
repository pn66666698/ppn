package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.dto.HotelOrderListDTO;
import com.ppn.bishe.dto.MerchantHotelOrderDTO;
import com.ppn.bishe.entity.THotelOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface HotelMerchantOrderMapper extends BaseMapper<THotelOrder> {

    Long countByCondition(@Param("userId") Integer userId,
                          @Param("key") String key);

    List<HotelOrderListDTO> queryByPage(@Param("userId") Integer userId,
                                        @Param("offset") Integer offset,
                                        @Param("pageSize") Integer pageSize,
                                        @Param("key") String key);

    MerchantHotelOrderDTO selectDetail(@Param("userId") Integer userId,
                                       @Param("orderId") Integer id);

    @Update("update t_hotel_order set order_status = 'completed',update_time = now() where order_id = #{orderId}")
    int updateOrderStatus(Integer orderId);
}
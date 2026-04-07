package com.ppn.bishe.mapper;

import com.ppn.bishe.dto.AdminHotelOrderDTO;
import com.ppn.bishe.entity.THotelOrder;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/***
     @auth 潘
     com.ppn.bishe.mapper,
     30925
     2025/10/23
*/
@Mapper
@Repository
public interface AdminHotelOrderMapper {
     Long countByCondition(@Param("key") String key);

     List<AdminHotelOrderDTO> queryByPage(@Param("offset") Integer offset,
                                          @Param("pageSize") Integer pageSize,
                                          @Param("key") String key);

     AdminHotelOrderDTO getDetail(@Param("orderId") Integer orderId);

     @Update("update t_hotel_order set order_status = 'completed',update_time = now() where order_id = #{orderId}")
     int updateOrderStatus(Integer orderId);

     @Delete("delete from t_hotel_order where order_id = #{orderId}")
     int deleteOrder(Integer orderId);


     @Select("select * from t_hotel_order where hotel_id = #{hotelId}")
     List<THotelOrder> selectByHotelId(@Param("hotelId") Long hotelId);
}

package com.ppn.bishe.mapper;

import com.ppn.bishe.dto.AdminTravelOrderDetailDTO;
import com.ppn.bishe.dto.TravelOrderDTO;
import com.ppn.bishe.entity.TTravelOrder;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.mapper,
 30925
 2025/10/23
 */
@Repository
@Mapper
public interface AdminTravelOrderMapper {
 Long countByCondition(@Param("key") String key);

 List<TravelOrderDTO> queryPage(@Param("offset") Integer offset,
                                @Param("pageSize") Integer pageSize,
                                @Param("key") String key);

 AdminTravelOrderDetailDTO selectOrderDetailById(@Param("orderId") Integer orderId);

 @Update("update t_travel_order set order_status = 'completed',update_time = now()  where order_id = #{orderId}")
 int updateOrderStatus(Integer orderId);

 @Delete("delete from t_travel_order where order_id = #{orderId}")
 int deleteOrder(Integer orderId);

 @Select("select * from t_travel_order where route_id = #{routeId}")
    List<TTravelOrder> selectByRouteId(Long routeId);
}

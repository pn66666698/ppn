package com.ppn.bishe.mapper;

import com.ppn.bishe.dto.AdminTravelOrderDetailDTO;
import com.ppn.bishe.entity.TTravelOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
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
public interface TravelMerchantOrderMapper {
 Long countByCondition(@Param("userId") Integer userId,
                       @Param("key") String key);

 List<TTravelOrder> queryByPage(@Param("userId") Integer userId,
                                @Param("offset") Integer offset,
                                @Param("pageSize") Integer pageSize,
                                @Param("key") String key);

 AdminTravelOrderDetailDTO selectOrderDetailById(@Param("orderId") Integer orderId,
                                                 @Param("userId") Integer userId);


}

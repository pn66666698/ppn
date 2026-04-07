package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.THotelMerchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

@Repository
@Mapper
public interface THotelMerchantMapper extends BaseMapper<THotelMerchant> {
    int deleteByPrimaryKey(Integer merchantId);

    int insert(THotelMerchant record);

    int insertSelective(THotelMerchant record);

    THotelMerchant selectByPrimaryKey(Integer merchantId);

    int updateByPrimaryKeySelective(THotelMerchant record);

    int updateByPrimaryKey(THotelMerchant record);

    @Select("select * from t_hotel_merchant where user_id = #{id}")
    THotelMerchant selectByUserId(Integer id);
}
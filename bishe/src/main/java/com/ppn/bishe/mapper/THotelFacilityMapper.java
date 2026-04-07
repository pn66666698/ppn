package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.THotelFacility;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Repository
@Mapper
public interface THotelFacilityMapper extends BaseMapper<THotelFacility> {
    int deleteByPrimaryKey(Integer facilityId);

    int insert(THotelFacility record);

    int insertSelective(THotelFacility record);

    THotelFacility selectByPrimaryKey(Integer facilityId);

    int updateByPrimaryKeySelective(THotelFacility record);

    int updateByPrimaryKey(THotelFacility record);
}
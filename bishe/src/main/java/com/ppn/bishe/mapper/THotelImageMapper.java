package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.THotelImage;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Repository
@Mapper
public interface THotelImageMapper extends BaseMapper<THotelImage> {
    int deleteByPrimaryKey(Integer imageId);

    int insert(THotelImage record);

    int insertSelective(THotelImage record);

    THotelImage selectByPrimaryKey(Integer imageId);

    int updateByPrimaryKeySelective(THotelImage record);

    int updateByPrimaryKey(THotelImage record);
}
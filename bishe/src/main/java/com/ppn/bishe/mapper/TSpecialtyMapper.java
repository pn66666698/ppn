package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.TSpecialty;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TSpecialtyMapper extends BaseMapper<TSpecialty> {
    int deleteByPrimaryKey(Integer specialtyId);

    int insert(TSpecialty record);

    int insertSelective(TSpecialty record);

    TSpecialty selectByPrimaryKey(Integer specialtyId);

    int updateByPrimaryKeySelective(TSpecialty record);

    int updateByPrimaryKey(TSpecialty record);

    Long countSpecialty(@Param("key") String key);

    List<TSpecialty> listSpecialty(@Param("offset") Integer offset,
                                   @Param("pageSize") Integer pageSize,
                                   @Param("key") String key);
}
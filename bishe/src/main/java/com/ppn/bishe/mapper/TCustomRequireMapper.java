package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.TCustomRequire;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TCustomRequireMapper extends BaseMapper<TCustomRequire> {
    int deleteByPrimaryKey(Integer requireId);

    int insert(TCustomRequire record);

    int insertSelective(TCustomRequire record);

    TCustomRequire selectByPrimaryKey(Integer requireId);

    int updateByPrimaryKeySelective(TCustomRequire record);

    int updateByPrimaryKey(TCustomRequire record);

    Long countByCondition(@Param("userId") Integer userId,
                          @Param("key") String key);

    List<TCustomRequire> selectByPage(@Param("userId") Integer userId,
                                      @Param("offset") Integer offset,
                                      @Param("pageSize") Integer pageSize,
                                      @Param("key") String key);
}
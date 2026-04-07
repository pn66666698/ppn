package com.ppn.bishe.mapper;

import com.ppn.bishe.dto.AdminRequireUpdateDTO;
import com.ppn.bishe.entity.TCustomRequire;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.mapper,
 30925
 2025/10/27
 */
@Mapper
@Repository
public interface AdminRequireMapper {

 Long countByCondition(@Param("key") String key);

 List<TCustomRequire> selectByPage(@Param("offset") Integer offset,
                                   @Param("pageSize") Integer pageSize,
                                   @Param("key") String key);

 List<AdminRequireUpdateDTO> selectDetail(@Param("id") Integer id);
}

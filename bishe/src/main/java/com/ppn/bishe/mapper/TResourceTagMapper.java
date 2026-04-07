package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.TResourceTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TResourceTagMapper extends BaseMapper<TResourceTag> {
    int deleteByPrimaryKey(Integer id);

    int insert(TResourceTag record);

    int insertSelective(TResourceTag record);

    TResourceTag selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(TResourceTag record);

    int updateByPrimaryKey(TResourceTag record);


    /**
     * 2. 批量插入新关联（避免循环插入，提升性能）
     * @param resourceTagList 资源-标签关联列表
     */
    void batchInsertRelations(@Param("list") List<TResourceTag> resourceTagList);

    /**
     * 1. 根据资源类型+资源ID，删除所有旧关联（绑定前先清旧数据）
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     */
    void deleteOldRelations(
            @Param("resourceType") String resourceType,
            @Param("resourceId") Integer resourceId
    );

    void deleteTags(@Param("bindTagIds") List<Integer> bindTagIds);

    /**
     * 根据标签名称查询关联的景点ID
     * @param tagNames 标签名称列表（如["自然风光","亲子"]）
     * @return 景点ID列表
     */
    List<Integer> selectScenicIdsByTags(@Param("tagNames") List<String> tagNames);
}
package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.vo.TravelTagVO;
import com.ppn.bishe.entity.TTravelTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TTravelTagMapper extends BaseMapper<TTravelTag> {
    int deleteByPrimaryKey(Integer tagId);

    int insert(TTravelTag record);

    int insertSelective(TTravelTag record);

    TTravelTag selectByPrimaryKey(Integer tagId);

    int updateByPrimaryKeySelective(TTravelTag record);

    int updateByPrimaryKey(TTravelTag record);

    List<TTravelTag> selectTagPage(@Param("offset") int offset,
                                   @Param("pageSize") Integer pageSize,
                                   @Param("tagType") String tagType,
                                   @Param("keyword") String keyword);

    Long countTagPage(@Param("tagType") String tagType,
                      @Param("keyword") String keyword);

    // 查询热门标签（按关联数量排序）
    List<TravelTagVO> selectHotTags(@Param("tagType") String tagType,
                                    @Param("limit") Integer limit);

    /**
     * 1. 批量查询标签（根据标签ID列表）
     * @param tagIds 标签ID列表
     * @return 有效标签列表（不存在的标签会自动过滤）
     */
    List<TTravelTag> selectTagsByIds(@Param("tagIds") List<Integer> tagIds);

    /**
     * 2. 批量查询指定类型的有效标签（过滤类型不匹配的标签）
     * @param tagIds 标签ID列表
     * @param tagType 目标标签类型（如 travel_route）
     * @return 类型匹配的有效标签列表
     */
    List<TTravelTag> selectValidTagsByType(
            @Param("tagIds") List<Integer> tagIds,
            @Param("tagType") String tagType
    );

    List<TTravelTag> selectByResourceId(Integer resourceId);
}
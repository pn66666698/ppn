package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TTravelTag;

import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/14
 */
public interface TTravelTagService {
 Result<?> queryTagPage(Integer pageNum, Integer pageSize, String tagType, String keyword);

 Result<?> addTag(TTravelTag tag);

 Result<?> updateTag(TTravelTag tag);

 Result<?> deleteTag(Integer tagId);

 Result<?> getTagList(String tagType);

 Result<?> getTagById(Integer tagId);


 Result<?> bindResourceTag(Integer resourceId, List<Integer> tagIds);

 Result<?> unbindResourceTag(Integer resourceId, List<Integer> tagIds);

    Result<?> getResourceTagList(Integer resourceId);

    Result<?> getAll();
}

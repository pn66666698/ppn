package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.HotelCommentDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.vo.HotelCommentVO;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/10
 */
public interface HotelCommentService {
 PageResult<HotelCommentDTO> queryCommentPage(Integer hotelId, Integer pageNum, Integer pageSize, Integer score);

 Result<?> deleteComment(Integer commentId);

 Result<?> addComment(Integer hotelId,HotelCommentVO hotelCommentVO);
}

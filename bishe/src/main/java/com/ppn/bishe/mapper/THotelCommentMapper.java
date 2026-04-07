package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.dto.HotelCommentDTO;
import com.ppn.bishe.entity.THotelComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface THotelCommentMapper extends BaseMapper<THotelComment> {
    int deleteByPrimaryKey(Integer commentId);

    int insert(THotelComment record);

    int insertSelective(THotelComment record);

    THotelComment selectByPrimaryKey(Integer commentId);

    int updateByPrimaryKeySelective(THotelComment record);

    int updateByPrimaryKey(THotelComment record);


    /**
     * 按酒店查询点评总条数
     * @param hotelId 酒店ID
     * @param score 筛选评分（可为null）
     * @return 总条数
     */

    Long countByHotel(@Param("hotelId") Integer hotelId, @Param("score") Integer score);

    /**
     * 分页查询酒店点评
     * @param hotelId 酒店ID
     * @param score 筛选评分（可为null）
     * @param offset 偏移量
     * @param pageSize 每页条数
     * @return 点评列表
     */

    List<HotelCommentDTO> selectByHotelPage(
            @Param("hotelId") Integer hotelId,
            @Param("score") Integer score,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);

    Double calculateHotelAvgScore(Integer hotelId);

    @Select("select * from t_hotel_comment where hotel_order_id = #{hotelOrderId}")
    THotelComment selectByOrderId(Integer hotelOrderId);
}
package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.THotelRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface THotelRoomMapper extends BaseMapper<THotelRoom> {
    int deleteByPrimaryKey(Integer roomId);

    int insert(THotelRoom record);

    int insertSelective(THotelRoom record);

    THotelRoom selectByPrimaryKey(Integer roomId);

    int updateByPrimaryKeySelective(THotelRoom record);

    int updateByPrimaryKey(THotelRoom record);

    /**
     * 分页查询房型列表（不依赖插件）
     * @param hotelId 酒店ID
     * @param key 搜索关键字
     * @param offset 偏移量（从第几条开始）
     * @param pageSize 每页条数
     */
    List<THotelRoom> selectRoomPage(
            @Param("hotelId") Integer hotelId,
            @Param("key") String key,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize
    );

    /**
     * 查询符合条件的总条数（不依赖插件）
     * @param hotelId 酒店ID
     * @param key 搜索关键字
     */
    Long selectRoomTotal(
            @Param("hotelId") Integer hotelId,
            @Param("key") String key
    );

    /**
     * 原子扣减库存（并发安全）
     * SQL逻辑：仅当库存 >= 订单数量时，才扣减库存，确保原子性
     * @param roomId 房型ID
     * @param roomNum 订单房间数
     * @return 影响行数（1=扣减成功，0=库存不足）
     */
    int deductRoomStock(
            @Param("roomId") Integer roomId,
            @Param("roomNum") Integer roomNum
    );

    /**
     * 原子增加房型库存（取消订单时恢复）
     * @param roomId 房型ID
     * @param roomNum 恢复的房间数量（订单中的预订数量）
     * @return 影响行数（1=成功，0=失败）
     */
    int increaseRoomStock(
            @Param("roomId") Integer roomId,
            @Param("roomNum") Integer roomNum
    );

    @Update("update t_hotel_room set stock = stock + #{roomNum},update_time = now() where room_id = #{roomId}")
    void updateRoomNum(@Param("roomId") Integer roomId,@Param("roomNum") Integer roomNum);
}
package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.THotelRoom;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/10
 */
public interface HotelRoomService {
 Result<?> addHotelRoom(THotelRoom tHotelRoom);
 Result<?> deleteHotelRoom(Integer roomId);
 Result<?> updateHotelRoom(THotelRoom hotelRoom);

 Result<?> queryPage(Integer hotelId, Integer pageNum, Integer pageSize, String key);
}

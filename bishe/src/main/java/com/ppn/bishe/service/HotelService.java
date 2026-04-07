package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.THotel;
import com.ppn.bishe.vo.HotelFacilityVO;
import com.ppn.bishe.vo.HotelVO;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/10
 */
public interface HotelService {
 Result<?> getAllHotel();

 Result<?> addHotel(HotelVO hotelVO);

 Result<?> getAllMerchant();

 Result<?> editHotel(THotel tHotel);

 Result<?> queryByPage(Integer pageNum, Integer pageSize, String key);

    Result<?> deleteHotel(Integer id);

    Result<?> getHotelFacility(Integer id);

    Result<?> addHotelFacility(HotelFacilityVO hotelFacilityVO);

    Result<?> deleteHotelFacility(Integer id);

    Result<?> editHotelFacility(HotelFacilityVO hotelFacilityVO);

    Result<?> getDetail(Integer hotelId);

    Result<?> queryMerchantHotelPage(Integer pageNum, Integer pageSize, String key);
}

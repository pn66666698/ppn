package com.ppn.bishe.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.*;
import com.ppn.bishe.mapper.*;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.HotelRoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.ppn.bishe.common.StatusCode.ERROR;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/10
 */
@Service
@Slf4j
public class HotelRoomServiceImpl implements HotelRoomService {
 @Autowired
 private THotelRoomMapper tHotelRoomMapper;

 @Autowired
 private TUserMapper userMapper;

 @Autowired
 private THotelMapper tHotelMapper;

 @Autowired
 private THotelMerchantMapper tHotelMerchantMapper;

 @Autowired
 private THotelOrderMapper orderMapper;
 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> addHotelRoom(THotelRoom tHotelRoom) {
  try {
   // 1. 基础参数校验
   if (tHotelRoom == null) {
    return new Result<>(false, ERROR, "房型信息不能为空");
   }

   // 1.1 必传字段校验
   Integer hotelId = tHotelRoom.getHotelId();
   if (hotelId == null || hotelId <= 0) {
    return new Result<>(false, ERROR, "酒店ID必须为正整数");
   }
   if (tHotelRoom.getRoomName() == null || tHotelRoom.getRoomName().trim().isEmpty()) {
    return new Result<>(false, ERROR, "房型名称不能为空");
   }
   if (tHotelRoom.getPrice() == null || tHotelRoom.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
    return new Result<>(false, ERROR, "单价必须大于0");
   }
   if (tHotelRoom.getStock() == null || tHotelRoom.getStock() < 0) {
    return new Result<>(false, ERROR, "库存不能为负数");
   }

   // 2. 校验酒店是否存在
   THotel hotel = tHotelMapper.selectById(hotelId);
   if (hotel == null) {
    return new Result<>(false, ERROR, "关联的酒店不存在或已被删除");
   }

   // 3. 获取当前用户并校验权限
   String currentUserName = SecurityUtil.getCurrentUsername();
   TUser user = userMapper.getUserByName(currentUserName);
   if (user == null) {
    log.error("添加房型失败：当前登录用户[{}]不存在", currentUserName);
    return new Result<>(false, ERROR, "当前登录状态异常，请重新登录");
   }

   // 3.1 非管理员角色需校验商家权限
   if (!"admin".equals(user.getRole().toString())) {
    // 3.1.1 校验是否为酒店商家
    THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(user.getUserId());
    if (merchant == null) {
     return new Result<>(false, ERROR, "您的账号未关联商家信息，无法添加房型");
    }
    // 3.1.2 校验是否为当前酒店的商家
    if (!merchant.getMerchantId().equals(hotel.getMerchantId())) {
     log.warn("商家[{}]尝试添加非自有酒店的房型：酒店ID[{}]", currentUserName, hotelId);
     return new Result<>(false, ERROR, "无权限为该酒店添加房型");
    }
   }
   // 4. 补充默认值和时间戳
   tHotelRoom.setCreateTime(LocalDateTime.now());
   tHotelRoom.setUpdateTime(LocalDateTime.now());
   // 处理可选字段默认值（如面积为空时设为0）
   if (tHotelRoom.getArea() == null) {
    tHotelRoom.setArea(BigDecimal.ZERO);
   }
   if (tHotelRoom.getFacilities() == null) {
    tHotelRoom.setFacilities(""); // 空字符串避免null
   }

   // 5. 执行添加操作
   int insert = tHotelRoomMapper.insert(tHotelRoom);
   if (insert <= 0) {
    log.error("添加房型失败：数据库插入失败，房型信息={}", tHotelRoom);
    return new Result<>(false, ERROR, "房型添加失败，请重试");
   }

   // 6. 记录成功日志
   log.info("添加房型成功：房型ID[{}]，酒店ID[{}]，操作人[{}]",
           tHotelRoom.getRoomId(), hotelId, currentUserName);

   return new Result<>(true, StatusCode.OK, "房型添加成功", tHotelRoom.getRoomId());

  } catch (Exception e) {
   log.error("添加房型发生异常：房型信息={}", tHotelRoom, e);
   return new Result<>(false, ERROR, "添加房型失败：" + e.getMessage());
  }
 }

 /**
  * 修改房型信息
  * 支持修改：名称、面积、床型、价格、库存、设施
  * 不允许修改：关联的酒店ID（防止跨酒店篡改）
  */
 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> updateHotelRoom(THotelRoom hotelRoom) {
  try {
   // 1. 参数校验
   if (hotelRoom == null || hotelRoom.getRoomId() == null) {
    return new Result<>(false, ERROR, "房型ID不能为空");
   }
   Integer roomId = hotelRoom.getRoomId();

   // 2. 校验房型是否存在
   THotelRoom existingRoom = tHotelRoomMapper.selectById(roomId);
   if (existingRoom == null) {
    return new Result<>(false, ERROR, "该房型不存在或已被删除");
   }
   Integer hotelId = existingRoom.getHotelId(); // 从数据库获取原始酒店ID（防止篡改）

   // 3. 校验酒店是否存在
   THotel hotel = tHotelMapper.selectById(hotelId);
   if (hotel == null) {
    return new Result<>(false, ERROR, "房型所属酒店不存在");
   }

   // 4. 权限校验（同添加逻辑）
   String username = SecurityUtil.getCurrentUsername();
   if (!hasPermission(username, hotelId)) {
    return new Result<>(false, ERROR, "无权限修改该房型");
   }

   // 5. 校验修改参数合法性
   if (hotelRoom.getPrice() != null && hotelRoom.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
    return new Result<>(false, ERROR, "修改后的单价必须大于0");
   }
   if (hotelRoom.getStock() != null && hotelRoom.getStock() < 0) {
    return new Result<>(false, ERROR, "修改后的库存不能为负数");
   }

   // 6. 构建更新对象（仅允许修改指定字段，防止篡改酒店ID）
   THotelRoom updateRoom = new THotelRoom();
   updateRoom.setRoomId(roomId);
   // 可选字段：只更新非null的参数
   if (hotelRoom.getRoomName() != null) {
    updateRoom.setRoomName(hotelRoom.getRoomName().trim());
   }
   if (hotelRoom.getArea() != null) {
    updateRoom.setArea(hotelRoom.getArea());
   }
   if (hotelRoom.getBedType() != null) {
    updateRoom.setBedType(hotelRoom.getBedType().trim());
   }
   if (hotelRoom.getPrice() != null) {
    updateRoom.setPrice(hotelRoom.getPrice());
   }
   if (hotelRoom.getStock() != null) {
    updateRoom.setStock(hotelRoom.getStock());
   }
   if (hotelRoom.getFacilities() != null) {
    updateRoom.setFacilities(hotelRoom.getFacilities().trim());
   }
   if(hotelRoom.getImg() != null){
    updateRoom.setImg(hotelRoom.getImg());
   }
   updateRoom.setUpdateTime(LocalDateTime.now()); // 更新时间戳

   // 7. 执行更新
   int updateCount = tHotelRoomMapper.updateById(updateRoom);
   if (updateCount <= 0) {
    log.error("修改房型失败：roomId={}, 数据库更新失败", roomId);
    return new Result<>(false, ERROR, "修改失败，请重试");
   }

   log.info("修改房型成功：roomId={}, hotelId={}, 操作人={}", roomId, hotelId, username);
   return new Result<>(true, StatusCode.OK, "房型修改成功");

  } catch (Exception e) {
   log.error("修改房型异常：roomId={}", hotelRoom.getRoomId(), e);
   return new Result<>(false, ERROR, "修改失败：" + e.getMessage());
  }
 }

 @Override
 public Result<?> queryPage(Integer hotelId, Integer pageNum, Integer pageSize, String key) {
  try {
   // 1. 参数校验
   if (hotelId == null || hotelId <= 0) {
    return new Result<>(false, ERROR, "酒店ID必须为正整数");
   }
   // 处理页码和每页条数（防止非法值）
   pageNum = Math.max(pageNum, 1); // 页码最小为1
   pageSize = Math.min(Math.max(pageSize, 1), 100); // 每页条数1-100之间

   // 2. 校验酒店是否存在
   THotel hotel = tHotelMapper.selectById(hotelId);
   if (hotel == null) {
    return new Result<>(false, ERROR, "指定的酒店不存在");
   }
   // 4. 计算分页参数（不依赖插件，手动计算偏移量）
   int offset = (pageNum - 1) * pageSize; // 偏移量 = (页码-1) * 每页条数

   // 5. 执行查询（分两次查询：数据列表 + 总条数）
   List<THotelRoom> roomList = tHotelRoomMapper.selectRoomPage(hotelId, key, offset, pageSize);
   Long total = tHotelRoomMapper.selectRoomTotal(hotelId, key);

   // 6. 封装自定义分页结果
   PageResult<THotelRoom> pageResult = new PageResult<>(total, roomList);

   log.info("查询酒店[{}]的房型成功，页码[{}]，条数[{}]，总记录数[{}]",
           hotelId, pageNum, pageSize, total);
   return new Result<>(true, StatusCode.OK, "查询成功", pageResult);

  } catch (Exception e) {
   log.error("分页查询房型异常：hotelId={}, pageNum={}, pageSize={}, key={}",
           hotelId, pageNum, pageSize, key, e);
   return new Result<>(false, ERROR, "查询失败：" + e.getMessage());
  }
 }

 // 权限校验方法（保持不变）
 private boolean hasQueryPermission(Integer hotelId) {
  String username = SecurityUtil.getCurrentUsername();
  TUser user = userMapper.getUserByName(username);
  if (user == null) {
   return false;
  }

  String role = user.getRole().toString();
  if ("admin".equals(role) || "user".equals(role)) {
   return true;
  }

  if ("hotel_merchant".equals(role)) {
   THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(user.getUserId());
   if (merchant == null) {
    return false;
   }
   THotel hotel = tHotelMapper.selectById(hotelId);
   return hotel != null && hotel.getMerchantId().equals(merchant.getMerchantId());
  }

  return false;
 }


 /**
  * 删除房型
  * 前提：无未完成的关联订单（防止删除后订单数据异常）
  */
 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> deleteHotelRoom(Integer roomId) {
  try {
   // 1. 参数校验
   if (roomId == null || roomId <= 0) {
    return new Result<>(false, ERROR, "房型ID必须为正整数");
   }

   // 2. 校验房型是否存在
   THotelRoom room = tHotelRoomMapper.selectById(roomId);
   if (room == null) {
    return new Result<>(false, ERROR, "该房型不存在或已被删除");
   }
   Integer hotelId = room.getHotelId();

   // 3. 校验权限
   String username = SecurityUtil.getCurrentUsername();
   if (!hasPermission(username, hotelId)) {
    return new Result<>(false, ERROR, "无权限删除该房型");
   }

   // 4. 检查是否有关联的未完成订单（核心校验）
   long unfinishOrderCount = orderMapper.selectCount(
           new QueryWrapper<THotelOrder>()
                   .eq("room_id", roomId)
                   .in("order_status", 0, 1, 2) // 假设0-待支付，1-已支付，2-已入住（未完成状态）
   );
   if (unfinishOrderCount > 0) {
    return new Result<>(false, ERROR, "该房型存在未完成的订单，无法删除");
   }

   // 5. 执行删除
   int deleteCount = tHotelRoomMapper.deleteById(roomId);
   if (deleteCount <= 0) {
    log.error("删除房型失败：roomId={}, 数据库删除失败", roomId);
    return new Result<>(false, ERROR, "删除失败，请重试");
   }

   log.info("删除房型成功：roomId={}, hotelId={}, 操作人={}", roomId, hotelId, username);
   return new Result<>(true, StatusCode.OK, "房型删除成功");

  } catch (Exception e) {
   log.error("删除房型异常：roomId={}", roomId, e);
   return new Result<>(false, ERROR, "删除失败：" + e.getMessage());
  }
 }

 /**
  * 权限校验工具方法（复用逻辑）
  * @return true-有权限，false-无权限
  */
 private boolean hasPermission(String username, Integer hotelId) {
  // 获取当前用户
  THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(
          userMapper.getUserByName(username).getUserId()
  );
  // 管理员直接有权限
  if ("admin".equals(userMapper.getUserByName(username).getRole().toString())) {
   return true;
  }
  // 商家需校验是否归属该酒店
  return merchant != null && merchant.getMerchantId().equals(tHotelMapper.selectById(hotelId).getMerchantId());
 }
}

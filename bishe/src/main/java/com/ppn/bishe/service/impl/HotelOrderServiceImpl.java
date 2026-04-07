package com.ppn.bishe.service.impl;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.constants.MQConstants;
import com.ppn.bishe.dto.HotelOrderDTO;
import com.ppn.bishe.dto.OrderDetailDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.THotel;
import com.ppn.bishe.entity.THotelOrder;
import com.ppn.bishe.entity.THotelRoom;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.THotelMapper;
import com.ppn.bishe.mapper.THotelOrderMapper;
import com.ppn.bishe.mapper.THotelRoomMapper;
import com.ppn.bishe.mapper.TUserMapper;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.HotelOrderService;
import com.ppn.bishe.vo.AddHotelOrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static com.ppn.bishe.common.StatusCode.ERROR;
import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/11
 */
@Service
@Slf4j
public class HotelOrderServiceImpl implements HotelOrderService {
 @Autowired
 private THotelMapper hotelMapper;

 @Autowired
 private TUserMapper userMapper;

 @Autowired
 private THotelOrderMapper orderMapper;

 @Autowired
 private THotelRoomMapper hotelRoomMapper; // 新增：房间表Mapper
 @Autowired
 private RabbitTemplate rabbitTemplate;
 @Override
 public Result<?> queryToPayPage(Integer pageNum, Integer pageSize, String key) {
  try {
   TUser user = getCurrentUser();
   if (user == null) {
    return new Result<>(false,ERROR, "用户未登录");
   }
   // 计算分页偏移量（避免pageNum为0的情况）
   int page = Math.max(pageNum, 1);
   Integer offset = (page - 1) * pageSize;
   // 查询总数和分页数据
   Long total = orderMapper.countToPayCondition(user.getUserId(), key);
   List<HotelOrderDTO> orderList = orderMapper.selectToPayByPage(
           user.getUserId(), offset, pageSize, key);
   // 构建分页结果
   PageResult<HotelOrderDTO> pageResult = new PageResult<>(total, orderList);
   return new Result<>(true,OK, "查询成功", pageResult);
  } catch (Exception e) {
   log.error("订单分页查询失败", e);
   return new Result<>(false, ERROR, "查询失败：" + e.getMessage());
  }
 }

 @Override
 public Result<?> delete(Integer orderId) {
  TUser user = getCurrentUser();
  if (user == null) {
   return new Result<>(false,ERROR, "用户未登录");
  }
  THotelOrder order = orderMapper.selectByPrimaryKey(orderId);
  if (order == null) {
   return new Result<>(false,ERROR, "订单不存在");
  }
  if (!order.getUserId().equals(user.getUserId())) {
   return new Result<>(false,ERROR, "无权限删除该订单");
  }
  if(!"completed".equals(order.getOrderStatus()) && !"cancelled".equals(order.getOrderStatus())){
   return new Result<>(false,ERROR, "只能删除已取消或者已完成的订单");
  }
  int result = orderMapper.deleteByPrimaryKey(orderId);
  if (result > 0) {
   return new Result<>(true,OK, "删除成功");
  }
  return new Result<>(false,ERROR, "删除失败");
 }

 /**
  * 取消酒店订单（含库存恢复）
  * 事务控制：确保“订单取消”和“库存恢复”原子性
  */
 @Override
 @Transactional(rollbackFor = Exception.class) // 所有异常都触发回滚
 public Result<?> cancelOrder(Integer orderId) {
  try {
   // 1. 获取当前登录用户（校验登录状态）
   TUser user = getCurrentUser();
   if (user == null) {
    log.warn("取消订单失败：用户未登录，订单ID：{}", orderId);
    return new Result<>(false, StatusCode.ERROR, "用户未登录");
   }

   // 2. 查询订单（校验订单是否存在）
   THotelOrder order = orderMapper.selectById(orderId);
   if (order == null) {
    log.warn("取消订单失败：订单不存在，订单ID：{}", orderId);
    return new Result<>(false, StatusCode.ERROR, "订单不存在");
   }

   // 3. 校验订单归属（防止越权操作他人订单）
   if (!order.getUserId().equals(user.getUserId())) {
    log.warn("取消订单失败：用户越权操作，用户ID：{}，订单ID：{}", user.getUserId(), orderId);
    return new Result<>(false, StatusCode.ERROR, "无权操作此订单");
   }

   // 4. 校验订单状态（仅“待支付”订单可取消，避免重复取消）
   String currentStatus = String.valueOf(order.getOrderStatus()); // 兼容Object类型
   if (!"to_pay".equals(currentStatus)) {
    log.warn("取消订单失败：订单状态不允许取消，订单ID：{}，当前状态：{}", orderId, currentStatus);
    return new Result<>(false, StatusCode.ERROR, "仅待支付订单可取消（当前状态：" + currentStatus + "）");
   }

   // 5. 校验订单中的房型ID和房间数（避免无效库存操作）
   Integer roomId = order.getRoomId();
   Integer roomNum = order.getRoomNum();
   if (roomId == null || roomNum == null || roomNum <= 0) {
    log.error("取消订单失败：订单数据异常，订单ID：{}，房型ID：{}，房间数：{}", orderId, roomId, roomNum);
    return new Result<>(false, StatusCode.ERROR, "订单数据异常，无法恢复库存");
   }

   // 6. 查询对应的房型（校验房型是否有效，防止房型已被删除）
   THotelRoom room = hotelRoomMapper.selectById(roomId);
   if (room == null) {
    log.error("取消订单失败：房型不存在，订单ID：{}，房型ID：{}", orderId, roomId);
    return new Result<>(false, StatusCode.ERROR, "房型已不存在，无法恢复库存");
   }

   // 7. 核心：恢复房型库存（原子更新，避免并发问题）
   // SQL逻辑：stock = stock + 订单房间数（基于订单中的roomNum精确恢复）
   int stockAffectRows = hotelRoomMapper.increaseRoomStock(roomId, roomNum);
   if (stockAffectRows == 0) {
    log.error("取消订单失败：库存恢复失败，订单ID：{}，房型ID：{}，恢复数量：{}", orderId, roomId, roomNum);
    throw new RuntimeException("库存恢复失败，取消订单终止"); // 触发事务回滚
   }
   log.info("订单库存恢复成功：订单ID：{}，房型ID：{}，恢复数量：{}，恢复后库存：{}",
           orderId, roomId, roomNum, room.getStock() + roomNum);

   // 8. 更新订单状态为“已取消”
   THotelOrder updateOrder = new THotelOrder();
   updateOrder.setOrderId(orderId);
   updateOrder.setOrderStatus("cancelled"); // 与数据库enum值一致
   updateOrder.setUpdateTime(new Date());
   int orderAffectRows = orderMapper.updateById(updateOrder);
   if (orderAffectRows == 0) {
    log.error("取消订单失败：订单状态更新失败，订单ID：{}", orderId);
    throw new RuntimeException("订单状态更新失败，取消订单终止"); // 触发事务回滚
   }
   log.info("订单取消成功：订单ID：{}，用户ID：{}", orderId, user.getUserId());
   // 9. 返回成功结果
   return new Result<>(true, StatusCode.OK, "订单已取消，库存已恢复");

  } catch (RuntimeException e) {
   // 捕获自定义异常，事务自动回滚
   log.error("取消订单异常：订单ID：{}，异常信息：{}", orderId, e.getMessage(), e);
   return new Result<>(false, StatusCode.ERROR, "取消失败：" + e.getMessage());
  } catch (Exception e) {
   // 捕获其他未知异常
   log.error("取消订单未知异常：订单ID：{}", orderId, e);
   return new Result<>(false, StatusCode.ERROR, "取消失败，请联系客服");
  }
 }

 @Override
 public Result<?> getOrderDetail(Integer orderId) {
  try {
   // 1. 验证登录状态
   TUser currentUser = getCurrentUser();
   if (currentUser == null) {
    return new Result<>(false, ERROR, "用户未登录");
   }
   Integer userId = currentUser.getUserId();
   // 2. 查询订单并验证归属
   THotelOrder order = orderMapper.selectById(orderId);
   if (order == null) {
    return new Result<>(false, ERROR, "订单不存在");
   }
   if (!order.getUserId().equals(userId)) {
    return new Result<>(false, ERROR, "无权查看此订单");
   }
   // 3. 查询酒店信息（封面图直接取自t_hotel.cover_img）
   THotel hotel = hotelMapper.selectById(order.getHotelId());
   if (hotel == null) {
    return new Result<>(false,ERROR, "酒店信息不存在");
   }
   // 4. 查询房间信息（t_hotel_room）
   THotelRoom room = null;
   if (order.getRoomId() != null) {
    room = hotelRoomMapper.selectById(order.getRoomId());
   }
   // 5. 封装VO
   OrderDetailDTO detailVO = new OrderDetailDTO();
   // 复制订单信息
   BeanUtils.copyProperties(order, detailVO);
   detailVO.setOrderStatusText(convertStatusText(order.getOrderStatus().toString()));
   // 设置酒店信息（封面图来自酒店表自身的cover_img）
   detailVO.setHotelId(hotel.getHotelId());
   detailVO.setHotelName(hotel.getHotelName());
   detailVO.setHotelAddress(hotel.getAddress());
   detailVO.setHotelPhone(hotel.getPhone());
   detailVO.setStarLevel(hotel.getStarLevel());
   detailVO.setHotelCoverImage(hotel.getCoverImg()); // 核心调整：直接使用酒店表封面图
   detailVO.setHotelDesc(hotel.getDetailDesc());

   // 设置房间信息
   if (room != null) {
    detailVO.setRoomId(room.getRoomId());
    detailVO.setRoomName(room.getRoomName());
    detailVO.setRoomArea(room.getArea());
    detailVO.setBedType(room.getBedType());
    detailVO.setRoomFacilities(room.getFacilities());
    detailVO.setRoomPrice(room.getPrice());
   }

   return new Result<>(true,OK, "查询成功", detailVO);

  } catch (Exception e) {
   log.error("查询订单详情失败，订单ID：{}", orderId, e);
   return new Result<>(false,ERROR, "查询失败：" + e.getMessage());
  }
 }




 /**
  * 添加酒店订单（核心：悲观锁防超卖 + 事务原子性）
  */
 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> addHotelOrder(AddHotelOrderVO orderVO) {
  try {
   // 1. 获取当前登录用户ID
   Integer userId = getCurrentUser().getUserId();
   if (userId == null) {
    return new Result<>(true,ERROR, "用户未登录，请先登录");
   }

   // 2. 校验酒店存在且营业
   THotel hotel = hotelMapper.selectById(orderVO.getHotelId());
   if (hotel == null) {
    return new Result<>(false,StatusCode.ERROR, "指定酒店不存在");
   }
   if (hotel.getStatus() != 1) {
    return new Result<>(false,StatusCode.ERROR, "该酒店已停业，无法预订");
   }

   // 3. 校验房型存在且属于当前酒店
   THotelRoom room = hotelRoomMapper.selectById(orderVO.getRoomId());
   if (room == null) {
    return new Result<>(false,StatusCode.ERROR, "指定房型不存在");
   }
   if (!room.getHotelId().equals(orderVO.getHotelId())) {
    return new Result<>(false,StatusCode.ERROR, "房型不属于当前酒店");
   }
   // 4. 校验时间合法性
   LocalDateTime checkIn = orderVO.getCheckInTime();
   LocalDateTime checkOut = orderVO.getCheckOutTime();
   if (checkOut.isBefore(checkIn) || checkOut.isEqual(checkIn)) {
    return new Result<>(false,StatusCode.ERROR, "离店时间必须晚于入住时间");
   }
   long days = Duration.between(checkIn, checkOut).toHours() / 24;
   days = days < 1 ? 1 : days; // 不足1天按1天计算
   // 5. 原子扣减库存（并发安全）
   int affectRows = hotelRoomMapper.deductRoomStock(
           orderVO.getRoomId(),
           orderVO.getRoomNum()
   );
   if (affectRows == 0) {
    return new Result<>(false,StatusCode.ERROR, "房型库存不足，当前剩余：" + room.getStock() + "间");
   }
   // 6. 生成唯一订单号
   String orderNo = System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(24);
   // 7. 计算总价（BigDecimal精确计算，避免精度丢失）
   BigDecimal roomPrice = room.getPrice(); // 假设room.getPrice()返回BigDecimal
   BigDecimal totalPrice = roomPrice
           .multiply(BigDecimal.valueOf(orderVO.getRoomNum())) // 单价 × 房间数
           .multiply(BigDecimal.valueOf(days)); // × 天数
   // 8. 构建订单实体（严格匹配字段类型）
   THotelOrder hotelOrder = new THotelOrder();
   hotelOrder.setUserId(userId);
   hotelOrder.setHotelId(orderVO.getHotelId());
   hotelOrder.setRoomId(orderVO.getRoomId());
   hotelOrder.setOrderNo("HT"+orderNo);
   hotelOrder.setCheckInTime(checkIn);
   hotelOrder.setCheckOutTime(checkOut);
   hotelOrder.setRoomType(room.getRoomName());
   hotelOrder.setRoomNum(orderVO.getRoomNum());
   hotelOrder.setTotalPrice(totalPrice); // 赋值BigDecimal类型
   hotelOrder.setOrderStatus("to_pay"); // 实体类是Object类型，字符串兼容
   hotelOrder.setContactName(orderVO.getContactName());
   hotelOrder.setContactPhone(orderVO.getContactPhone());
   // 关键：LocalDateTime转换为Date（通过Timestamp中转）
   hotelOrder.setCreateTime(Timestamp.valueOf(LocalDateTime.now()));
   hotelOrder.setUpdateTime(Timestamp.valueOf(LocalDateTime.now()));
   hotelOrder.setPayTime(null); // 未支付时为null

   // 9. 保存订单
   orderMapper.insert(hotelOrder);


   //发送延迟消息，检测订单支付状态
   rabbitTemplate.convertAndSend(
           MQConstants.HOTEL_DELAY_EXCHANGE_NAME,
           MQConstants.HOTEL_DELAY_ROUTING_KEY,
           hotelOrder.getOrderNo(),
           message -> {
            message.getMessageProperties().setDelay(MQConstants.TEST_DELAY_TIME);
            return message;
           }

   );
   return new Result<>(true,StatusCode.OK,"订单创建成功", "HT"+orderNo);

  } catch (Exception e) {
   e.printStackTrace();
   return new Result<>(false,StatusCode.ERROR, "订单创建失败：" + e.getMessage());
  }
 }

 @Override
 public Result<?> queryToGoPage(Integer pageNum, Integer pageSize, String key) {
  try {
   TUser user = getCurrentUser();
   if (user == null) {
    return new Result<>(false,ERROR, "用户未登录");
   }
   // 计算分页偏移量（避免pageNum为0的情况）
   int page = Math.max(pageNum, 1);
   Integer offset = (page - 1) * pageSize;
   // 查询总数和分页数据
   Long total = orderMapper.countToGoCondition(user.getUserId(), key);
   List<HotelOrderDTO> orderList = orderMapper.selectToGoByPage(
           user.getUserId(), offset, pageSize, key);
   // 构建分页结果
   PageResult<HotelOrderDTO> pageResult = new PageResult<>(total, orderList);
   return new Result<>(true,OK, "查询成功", pageResult);
  } catch (Exception e) {
   log.error("订单分页查询失败", e);
   return new Result<>(false, ERROR, "查询失败：" + e.getMessage());
  }
 }

 @Override
 public Result<?> queryAllPage(Integer pageNum, Integer pageSize, String key) {
  try {
   TUser user = getCurrentUser();
   if (user == null) {
    return new Result<>(false,ERROR, "用户未登录");
   }
   // 计算分页偏移量（避免pageNum为0的情况）
   int page = Math.max(pageNum, 1);
   Integer offset = (page - 1) * pageSize;
   // 查询总数和分页数据
   Long total = orderMapper.countAllCondition(user.getUserId(), key);
   List<HotelOrderDTO> orderList = orderMapper.selectAllPage(
           user.getUserId(), offset, pageSize, key);
   // 构建分页结果
   PageResult<HotelOrderDTO> pageResult = new PageResult<>(total, orderList);
   return new Result<>(true,OK, "查询成功", pageResult);
  } catch (Exception e) {
   log.error("订单分页查询失败", e);
   return new Result<>(false, ERROR, "查询失败：" + e.getMessage());
  }
 }


 // 状态转换为中文
 private String convertStatusText(String status) {
  switch (status) {
   case "to_pay": return "待支付";
   case "paid": return "已支付";
   case "completed": return "已完成";
   case "cancelled": return "已取消";
   default: return "未知状态";
  }
 }



 private TUser getCurrentUser() {
  String username = SecurityUtil.getCurrentUsername();
  return userMapper.getUserByName(username);

 }
}

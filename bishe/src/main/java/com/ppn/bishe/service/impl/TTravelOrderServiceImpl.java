package com.ppn.bishe.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.constants.MQConstants;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.dto.TravelOrderDetailDTO;
import com.ppn.bishe.dto.TravelOrderListDTO;
import com.ppn.bishe.entity.TTravelOrder;
import com.ppn.bishe.entity.TTravelRoute;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.TTravelOrderMapper;
import com.ppn.bishe.mapper.TTravelRouteMapper;
import com.ppn.bishe.mapper.TUserMapper;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.TTravelOrderService;
import com.ppn.bishe.utils.OrderValidationUtils;
import com.ppn.bishe.vo.AddTravelOrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/13
 */
@Service
@Slf4j
public class TTravelOrderServiceImpl extends ServiceImpl<TTravelOrderMapper, TTravelOrder> implements TTravelOrderService {

 @Autowired
 private TTravelOrderMapper travelOrderMapper;

  @Autowired
  private TTravelRouteMapper travelRouteMapper;

  @Autowired
  private RabbitTemplate rabbitTemplate;

 /**
  * 分页查询用户旅游订单：用PageResult封装
  */
 @Override
 public Result<?> queryToPayPage(Integer pageNum, Integer pageSize, String key) {
  // 1. 校验用户登录状态
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false,StatusCode.ERROR, "用户未登录，请先登录");
  }

  // 2. 分页参数默认值
  pageNum = pageNum == null ? 1 : pageNum;
  pageSize = pageSize == null ? 10 : pageSize;
  int offset = (pageNum - 1) * pageSize; // 计算偏移量

  // 3. 查列表 + 总数
  List<TravelOrderListDTO> orderList = travelOrderMapper.selectUserTravelToPayOrderPage(
          currentUser.getUserId(), key, offset, pageSize
  );
  Long total = travelOrderMapper.countUserTraveToPaylOrder(currentUser.getUserId(), key);

  // 4. 用PageResult封装结果
  PageResult<TravelOrderListDTO> pageResult = new PageResult<>(total, orderList);
  return new Result<>(true, StatusCode.OK, "查询成功",pageResult);
 }

 /**
  * 删除旅游订单：仅允许删除“已完成”或“已取消”状态
  */
 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> delete(Integer orderId) {
  // 1. 校验用户登录状态
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false,StatusCode.ERROR, "用户未登录，请先登录");
  }
  // 2. 查询订单并校验归属
  TTravelOrder order = getById(orderId);
  if (order == null) {
   return new Result<>(false,StatusCode.ERROR, "订单不存在");
  }
  if (!order.getUserId().equals(currentUser.getUserId())) {
   return new Result<>(false,StatusCode.ERROR, "无权删除他人订单");
  }
  // 3. 校验订单状态（仅允许删除已完成/已取消）
  String orderStatus = order.getOrderStatus().toString();
  if (!"completed".equals(orderStatus) && !"cancelled".equals(orderStatus)) {
   return new Result<>(false,StatusCode.ERROR, "仅“已完成”或“已取消”的订单可删除");
  }
  // 4. 执行删除
  boolean removeSuccess = removeById(orderId);
  if (!removeSuccess) {
   return new Result<>(false,StatusCode.ERROR, "订单删除失败，请重试");
  }

  return new Result<>(true,StatusCode.OK,"订单删除成功");
 }

 /**
  * 取消旅游订单：仅允许取消“待支付”状态
  */
 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> cancelOrder(Integer orderId) {
  // 1. 校验用户登录状态
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false,StatusCode.ERROR, "用户未登录，请先登录");
  }

  // 2. 查询订单并校验归属
  TTravelOrder order = getById(orderId);
  if (order == null) {
   return new Result<>(false,StatusCode.ERROR, "订单不存在");
  }
  if (!order.getUserId().equals(currentUser.getUserId())) {
   return new Result<>(false,StatusCode.ERROR, "无权取消他人订单");
  }

  // 3. 校验订单状态（仅待支付可取消）
  if (!"to_pay".equals(order.getOrderStatus())) {
   return new Result<>(false,StatusCode.ERROR, "仅“待支付”的订单可取消");
  }

  // 4. 更新订单状态为“已取消”
  TTravelOrder updateOrder = new TTravelOrder();
  updateOrder.setOrderId(orderId);
  updateOrder.setOrderStatus("cancelled");
  updateOrder.setUpdateTime(new Date());
  boolean updateSuccess = updateById(updateOrder);
  if (!updateSuccess) {
   return new Result<>(false,StatusCode.ERROR, "订单取消失败，请重试");
  }

  return new Result<>(true,StatusCode.OK,"订单已成功取消");
 }

 /**
  * 查看旅游订单详情：含线路信息，防越权
  */
 @Override
 public Result<TravelOrderDetailDTO> getOrderDetail(Integer orderId) {
  // 1. 校验用户登录状态
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false,StatusCode.ERROR, "用户未登录，请先登录");
  }
  // 2. 查询详情（带用户ID过滤，防越权）
  TravelOrderDetailDTO detailDTO = travelOrderMapper.selectTravelOrderDetail(orderId, currentUser.getUserId());
  if (detailDTO == null) {
   return new Result<>(false,StatusCode.ERROR, "订单不存在或无权查看");
  }
  return new Result<>(true,StatusCode.OK, "查询成功",detailDTO);
 }

 @Override
 @Transactional // 添加事务注解，确保订单创建的原子性
 public Result<?> addTravelOrder(AddTravelOrderVO orderVO) {
  // 1. 校验当前用户是否登录
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false, StatusCode.ERROR, "用户未登录，请先登录");
  }

  // 2. 校验线路是否存在
  TTravelRoute tTravelRoute = travelRouteMapper.selectById(orderVO.getRouteId());
  if (tTravelRoute == null) {
   return new Result<>(false, StatusCode.ERROR, "线路不存在");
  }

  // 3. 补充校验参数（VO层未覆盖的校验）
  // 3.1 校验手机号格式
  if (!OrderValidationUtils.validatePhone(orderVO.getContactPhone())) {
   return new Result<>(false, StatusCode.ERROR, "联系人手机号格式错误");
  }
  // 3.2 校验出行人JSON格式及内容
  if (!OrderValidationUtils.validateTravelers(orderVO.getTravelers())) {
   return new Result<>(false, StatusCode.ERROR, "出行人信息格式错误（需包含姓名和18位身份证号）");
  }

  try {
   // 4. 构建订单对象
   TTravelOrder tTravelOrder = new TTravelOrder();
   tTravelOrder.setUserId(currentUser.getUserId());
   tTravelOrder.setRouteId(orderVO.getRouteId());

   // 4.1 生成更可靠的订单号（UUID全量+用户ID+时间戳，降低重复风险）
   String orderNo = "TR" + currentUser.getUserId() +
           "-" + System.currentTimeMillis() +
           "-" + UUID.randomUUID().toString().replaceAll("-", "");
   tTravelOrder.setOrderNo(orderNo);

   // 4.2 设置时间（统一用一个时间对象，避免微小差异）
   Date now = new Date();
   tTravelOrder.setOrderTime(now);
   tTravelOrder.setCreateTime(now);

   // 4.3 计算订单总价（预留扩展点，支持附加费用）
   BigDecimal totalPrice = tTravelRoute.getPrice();
   // 示例：若有保险费，可在此处累加 totalPrice = totalPrice.add(insuranceFee);
   tTravelOrder.setTotalPrice(totalPrice);

   // 4.4 设置其他字段（使用枚举避免硬编码）
   tTravelOrder.setOrderStatus("to_pay");
   tTravelOrder.setContactName(orderVO.getContactName());
   tTravelOrder.setContactPhone(orderVO.getContactPhone());
   tTravelOrder.setTravelers(orderVO.getTravelers());
   tTravelOrder.setUpdateTime(now);
   // 5. 保存订单
   boolean saveSuccess = save(tTravelOrder);
   if (!saveSuccess) {
    return new Result<>(false, StatusCode.ERROR, "添加失败");
   }

   //发送延迟消息，检测订单支付状态
   rabbitTemplate.convertAndSend(
           MQConstants.TRAVEL_DELAY_EXCHANGE_NAME,
           MQConstants.TRAVEL_DELAY_ROUTING_KEY,
           tTravelOrder.getOrderNo(),
           message -> {
            message.getMessageProperties().setDelay(MQConstants.TEST_DELAY_TIME);
            return message;
           }

   );
   return new Result<>(true, StatusCode.OK, "添加成功", tTravelOrder.getOrderNo());
  } catch (Exception e) {
   // 6. 捕获异常，返回友好提示（实际项目中可添加日志记录）
   return new Result<>(false, StatusCode.ERROR, "创建订单失败：" + e.getMessage());
  }
 }

 @Override
 public Result<?> queryPaidPage(Integer pageNum, Integer pageSize, String key) {
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false,StatusCode.ERROR, "用户未登录，请先登录");
  }

  // 2. 分页参数默认值
  pageNum = pageNum == null ? 1 : pageNum;
  pageSize = pageSize == null ? 10 : pageSize;
  int offset = (pageNum - 1) * pageSize; // 计算偏移量

  // 3. 查列表 + 总数
  List<TravelOrderListDTO> orderList = travelOrderMapper.selectUserTravelPaidOrderPage(
          currentUser.getUserId(), key, offset, pageSize
  );
  Long total = travelOrderMapper.countUserTravePaidlOrder(currentUser.getUserId(), key);

  // 4. 用PageResult封装结果
  PageResult<TravelOrderListDTO> pageResult = new PageResult<>(total, orderList);
  return new Result<>(true, StatusCode.OK, "查询成功",pageResult);
 }

 @Override
 public Result<?> queryAllPage(Integer pageNum, Integer pageSize, String key) {
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false,StatusCode.ERROR, "用户未登录，请先登录");
  }

  // 2. 分页参数默认值
  pageNum = pageNum == null ? 1 : pageNum;
  pageSize = pageSize == null ? 10 : pageSize;
  int offset = (pageNum - 1) * pageSize; // 计算偏移量

  // 3. 查列表 + 总数
  List<TravelOrderListDTO> orderList = travelOrderMapper.selectUserTravelAllOrderPage(
          currentUser.getUserId(), key, offset, pageSize
  );
  Long total = travelOrderMapper.countUserTraveAlllOrder(currentUser.getUserId(), key);

  // 4. 用PageResult封装结果
  PageResult<TravelOrderListDTO> pageResult = new PageResult<>(total, orderList);
  return new Result<>(true, StatusCode.OK, "查询成功",pageResult);
 }

 @Autowired
 private TUserMapper userMapper;
 private TUser getCurrentUser(){
  String username = SecurityUtil.getCurrentUsername();

  return userMapper.getUserByName(username);
 }
}

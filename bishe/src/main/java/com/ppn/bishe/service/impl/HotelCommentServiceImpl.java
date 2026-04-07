package com.ppn.bishe.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.HotelCommentDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.*;
import com.ppn.bishe.mapper.*;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.HotelCommentService;
import com.ppn.bishe.vo.HotelCommentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

import static com.ppn.bishe.common.StatusCode.ERROR;
import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/10
 */
@Service
@Slf4j
public class HotelCommentServiceImpl implements HotelCommentService {
 @Autowired
 private THotelCommentMapper hotelCommentMapper;
 @Autowired
 private THotelMapper hotelMapper;

 @Autowired
 private TUserMapper userMapper;
 @Autowired
 private THotelOrderMapper hotelOrderMapper;

 @Autowired
 private THotelMerchantMapper tHotelMerchantMapper;

 @Override
 public PageResult<HotelCommentDTO> queryCommentPage(Integer hotelId, Integer pageNum, Integer pageSize, Integer score) {
  // 1. 校验酒店是否存在
  THotel hotel = hotelMapper.selectById(hotelId);
  if (hotel == null) {
   log.warn("查询酒店点评失败：酒店ID={}不存在", hotelId);
   throw new IllegalArgumentException("指定的酒店不存在");
  }
  // 2. 计算分页参数（不依赖插件）
  int offset = (pageNum - 1) * pageSize; // 偏移量 = (页码-1) * 每页条数
  // 3. 查询总条数
  Long total = hotelCommentMapper.countByHotel(hotelId, score);

  // 4. 查询当前页数据
  List<HotelCommentDTO> commentList = hotelCommentMapper.selectByHotelPage(
          hotelId, score, offset, pageSize);

  // 5. 封装分页结果
  PageResult pageResult = new PageResult(total,commentList);

  log.info("查询酒店点评成功：hotelId={}, pageNum={}, pageSize={}, 总条数={}",
          hotelId, pageNum, pageSize, total);
  return pageResult;
 }

 @Override
 @Transactional
 public Result<?> deleteComment(Integer commentId) {
  THotelComment comment = hotelCommentMapper.selectById(commentId);
  if (comment == null) {
   log.warn("删除酒店点评失败：酒店点评ID={}不存在", commentId);
   return new Result<>(false, ERROR, "删除失败：指定的酒店点评不存在");
  }

  String username = SecurityUtil.getCurrentUsername();
  TUser user = userMapper.getUserByName(username);
  if (user == null) {
   log.warn("删除酒店点评失败：用户[{}]未登录或不存在", username);
   return new Result<>(false, ERROR, "删除失败：请重新登录");
  }

  // 管理员删除
  if ("admin".equals(user.getRole())) {
   hotelCommentMapper.deleteById(commentId);
   log.info("管理员删除点评成功：commentId={}, 操作人={}", commentId, user.getUserId());
   return new Result<>(true, OK, "删除成功", null);
  }

  // 商家删除
  else if ("hotel_merchant".equals(user.getRole())) {
   // 校验订单是否存在
   THotelOrder order = hotelOrderMapper.selectByPrimaryKey(comment.getHotelOrderId());
   if (order == null) {
    log.warn("商家删除点评失败：评论关联订单不存在，commentId={}", commentId);
    return new Result<>(false, ERROR, "删除失败：评论关联的订单已不存在");
   }

   // 校验酒店是否存在
   THotel hotel = hotelMapper.selectById(order.getHotelId());
   if (hotel == null) {
    log.warn("商家删除点评失败：订单关联酒店不存在，orderId={}", order.getOrderId());
    return new Result<>(false, ERROR, "删除失败：订单关联的酒店已不存在");
   }

   // 校验商家权限（假设tHotelMerchantMapper已定义selectByUserId方法）
   THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(user.getUserId());
   if (merchant == null || !merchant.getMerchantId().equals(hotel.getMerchantId())) {
    log.warn("商家删除点评失败：无权限，userId={}, merchantId={}", user.getUserId(), hotel.getMerchantId());
    return new Result<>(false, ERROR, "删除失败：无权限删除该酒店点评");
   }

   // 执行删除并返回成功
   hotelCommentMapper.deleteById(commentId);
   log.info("商家删除点评成功：commentId={}, 操作人={}", commentId, user.getUserId());
   return new Result<>(true, OK, "删除成功", null);
  }

  // 用户删除
  else if ("user".equals(user.getRole())) {
   if (!comment.getUserId().equals(user.getUserId())) {
    log.warn("用户删除点评失败：无权限，userId={}, commentUserId={}", user.getUserId(), comment.getUserId());
    return new Result<>(false, ERROR, "删除失败：无权限删除他人点评");
   }

   hotelCommentMapper.deleteById(commentId);
   log.info("用户删除点评成功：commentId={}, 操作人={}", commentId, user.getUserId());
   return new Result<>(true, OK, "删除成功", null);
  }

  // 未知角色
  else {
   log.warn("删除点评失败：未知角色，role={}", user.getRole());
   return new Result<>(false, ERROR, "删除失败：无权限删除该酒店点评");
  }
 }

 @Override
 public Result<?> addComment(Integer hotelId, HotelCommentVO hotelCommentVO) {
  try {
   // 1. 完整参数校验（避免空指针和无效参数）
   // 1.1 路径参数与VO核心参数非空校验
   if (hotelId == null) {
    log.warn("添加点评失败：酒店ID不能为空");
    return new Result<>(false, ERROR, "添加失败：酒店ID不能为空");
   }
   if (hotelCommentVO.getHotelOrderId() == null) {
    log.warn("添加点评失败：订单ID不能为空");
    return new Result<>(false, ERROR, "添加失败：订单ID不能为空");
   }
   if (hotelCommentVO.getScore() == null) {
    log.warn("添加点评失败：评分不能为空");
    return new Result<>(false, ERROR, "添加失败：评分不能为空");
   }
   String content = hotelCommentVO.getContent();
   if (content == null || content.trim().isEmpty()) {
    log.warn("添加点评失败：点评内容不能为空");
    return new Result<>(false, ERROR, "添加失败：点评内容不能为空");
   }

   // 1.2 业务规则校验（内容长度、评分范围）
   content = content.trim();
   if (content.length() < 5 || content.length() > 500) {
    log.warn("添加点评失败：内容长度不符合要求（5-500字），length={}", content.length());
    return new Result<>(false, ERROR, "添加失败：点评内容需5-500字");
   }
   if (hotelCommentVO.getScore() < 1 || hotelCommentVO.getScore() > 5) {
    log.warn("添加点评失败：评分超出1-5分范围，score={}", hotelCommentVO.getScore());
    return new Result<>(false, ERROR, "添加失败：评分必须为1-5分");
   }
   // 2. 登录用户校验（仅普通用户可评论）
   String username = SecurityUtil.getCurrentUsername();
   TUser currentUser = userMapper.getUserByName(username);
   if (currentUser == null) {
    log.warn("添加点评失败：用户[{}]未登录或账号失效", username);
    return new Result<>(false, ERROR, "添加失败：请重新登录");
   }
   if (!"user".equals(currentUser.getRole())) {
    log.warn("添加点评失败：非普通用户角色，role={}", currentUser.getRole());
    return new Result<>(false, ERROR, "添加失败：仅普通用户可发布点评");
   }
   Integer currentUserId = currentUser.getUserId();
   // 3. 订单合法性校验（精准查询，替代低效循环）
   Integer orderId = hotelCommentVO.getHotelOrderId();
   QueryWrapper<THotelOrder> orderWrapper = new QueryWrapper<>();
   orderWrapper.eq("order_id", orderId)          // 匹配用户传的订单ID
           .eq("user_id", currentUserId)     // 确保订单属于当前用户
           .eq("hotel_id", hotelId)          // 确保订单属于目标酒店
           .eq("order_status", "paid"); // 仅已完成订单可评论（修正原paid状态错误）

   THotelOrder targetOrder = hotelOrderMapper.selectOne(orderWrapper);
   if (targetOrder == null) {
    log.warn("添加点评失败：订单不满足条件，orderId={}, userId={}, hotelId={}",
            orderId, currentUserId, hotelId);
    return new Result<>(false, ERROR, "添加失败：无该酒店的已完成订单，无法评论");
   }

   // 4. 防重复评论校验（同一订单只能评论一次）
   QueryWrapper<THotelComment> commentWrapper = new QueryWrapper<>();
   commentWrapper.eq("hotel_order_id", orderId);
   THotelComment existingComment = hotelCommentMapper.selectOne(commentWrapper);
   if (existingComment != null) {
    log.warn("添加点评失败：订单已评论，orderId={}", orderId);
    return new Result<>(false, ERROR, "添加失败：该订单已发表过点评，不可重复提交");
   }

   // 5. 构建评论对象并保存
   THotelComment comment = new THotelComment();
   comment.setHotelOrderId(orderId);             // 关联校验通过的订单
   comment.setUserId(currentUserId);             // 关联评论用户
   comment.setContent(content);                  // 处理后的点评内容
   comment.setScore(hotelCommentVO.getScore());  // 评分
   comment.setImgUrls(hotelCommentVO.getImgUrls()); // 图片URL（逗号分隔存储）
   comment.setCreateTime(new Date());            // 系统生成评论时间

   hotelCommentMapper.insert(comment);
   log.info("添加酒店点评成功：hotelId={}, commentId={}, orderId={}, userId={}",
           hotelId, comment.getCommentId(), orderId, currentUserId);

   // 6. 返回成功结果（携带评论ID，方便前端后续操作）
   return new Result<>(true, OK, "点评提交成功", comment.getCommentId());

  } catch (Exception e) {
   // 捕获未知异常，避免接口报错，同时记录日志
   log.error("添加酒店点评异常：hotelId={}, orderId={}",
           hotelId, hotelCommentVO.getHotelOrderId(), e);
   return new Result<>(false, ERROR, "添加失败：系统异常，请稍后重试（" + e.getMessage() + "）");
  }
 }
}

package com.ppn.bishe.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.THotelMerchant;
import com.ppn.bishe.entity.TTravelRoute;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.THotelMerchantMapper;
import com.ppn.bishe.mapper.TTravelRouteMapper;
import com.ppn.bishe.mapper.TUserMapper;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.TTravelRouteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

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
public class TTravelRouteServiceImpl implements TTravelRouteService {
 @Autowired
 private TTravelRouteMapper tTravelRouteMapper;
 @Autowired
 private TUserMapper userMapper;
 @Autowired
 private THotelMerchantMapper hotelMerchantMapper;
 @Override
 public Result<?> addRoute(TTravelRoute tTravelRoute) {
  // 获取当前登录用户信息
  String username = SecurityUtil.getCurrentUsername();
  TUser user = userMapper.getUserByName(username);

  if (user == null) {
   log.error("添加旅游线路失败：用户不存在");
   return new Result<>(false, ERROR, "用户不存在");
  }

  // 状态默认值处理：如果未指定状态，默认设为上架(1)
  if (tTravelRoute.getStatus() == null) {
   tTravelRoute.setStatus(1);
   log.info("状态未指定，默认设置为上架状态");
  }

  // 设置时间
  Date now = new Date();
  tTravelRoute.setCreateTime(now);
  tTravelRoute.setUpdateTime(now);

  // 管理员操作逻辑
  if ("admin".equals(user.getRole())) {
   return handleAdminOperation(tTravelRoute, user);
  }
  // 旅游商家操作逻辑
  else if ("route_merchant".equals(user.getRole())) {
   return handleRouteMerchantOperation(tTravelRoute, user);
  }
  // 其他角色无权限
  else {
   log.warn("用户[{}]角色[{}]无权限添加旅游线路", user.getUserId(), user.getRole());
   return new Result<>(false, ERROR, "无权限添加旅游线路");
  }
 }

 @Override
 public Result<?> queryPage(Integer pageNum, Integer pageSize, String key) {

  Integer offset = (pageNum - 1) * pageSize;
  Long count = tTravelRouteMapper.countByCondition(key);
  List<TTravelRoute> list = tTravelRouteMapper.selectByPage(offset, pageSize, key);
  PageResult pageResult = new PageResult<>(count, list);
  return new Result<>(true, OK, "查询成功", pageResult);
 }

 /**
  * 旅游商家分页查询自己的路线
  */
 @Override
 public Result<?> queryPageMerchant(Integer pageNum, Integer pageSize, String key) {
  // 1. 校验分页参数合法性
  if (pageNum < 1 || pageSize < 1) {
   log.warn("商家分页参数异常：pageNum={}, pageSize={}", pageNum, pageSize);
   return new Result<>(false, ERROR, "页码和每页条数必须大于0");
  }
  // 2. 获取当前登录的旅游商家用户
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   log.error("商家查询路线失败：未获取到当前登录用户");
   return new Result<>(false, ERROR, "用户未登录");
  }
  // 3. 双重校验角色（Controller已有@PreAuthorize，此处防异常）
  if (!"route_merchant".equals(currentUser.getRole())) {
   log.warn("用户[{}]角色异常，非旅游商家却调用商家查询接口", currentUser.getUserId());
   return new Result<>(false, ERROR, "无权限查询商家路线");
  }
  // 4. 查询当前商家的merchantId（关联t_hotel_merchant表）
  THotelMerchant merchant = hotelMerchantMapper.selectOne(
          new QueryWrapper<THotelMerchant>().eq("user_id", currentUser.getUserId())
  );
  if (merchant == null) {
   log.error("旅游商家[{}]未找到关联的商家信息", currentUser.getUserId());
   return new Result<>(false, ERROR, "商家信息不存在，请先完成商家注册");
  }
  Integer sellerId = merchant.getMerchantId(); // 商家的路线sellerId = 自己的merchantId

  // 5. 计算分页偏移量
  Integer offset = (pageNum - 1) * pageSize;

  // 6. 执行查询：①查当前页数据 ②查总条数
  List<TTravelRoute> routeList = tTravelRouteMapper.selectMerchantRoutePage(
          offset, pageSize, key, sellerId
  );
  Long total = tTravelRouteMapper.selectMerchantRouteTotal(key, sellerId);

  // 7. 组装自定义分页结果（PageResult）
  PageResult<TTravelRoute> pageResult = new PageResult<>(total, routeList);

  // 8. 日志记录 + 返回结果
  log.info("旅游商家[{}]查询自己的路线成功：总条数={}, 当前页={}",
          sellerId, total, pageNum);
  return new Result<>(true, OK, "查询成功", pageResult);
 }

 /**
  * 删除旅游路线
  * 1. 管理员：可删除任何路线
  * 2. 旅游商家：仅可删除自己的路线（sellerId = 商家merchantId）
  */
 @Override
 public Result<?> deleteRoute(Integer routeId) {
  // 1. 校验路线是否存在
  TTravelRoute route = tTravelRouteMapper.selectById(routeId);
  if (route == null) {
   log.warn("删除路线失败：路线ID={}不存在", routeId);
   return new Result<>(false, ERROR, "路线不存在");
  }

  // 2. 获取当前用户并校验权限
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false, ERROR, "用户未登录");
  }

  // 3. 管理员删除逻辑：直接删除
  if ("admin".equals(currentUser.getRole())) {
   int delete = tTravelRouteMapper.deleteById(routeId);
   if (delete > 0) {
    log.info("管理员[{}]删除路线成功：路线ID={}", currentUser.getUserId(), routeId);
    return new Result<>(true, OK, "删除成功");
   }
   log.error("管理员[{}]删除路线失败：路线ID={}", currentUser.getUserId(), routeId);
   return new Result<>(false, ERROR, "删除失败");
  }

  // 4. 旅游商家删除逻辑：校验路线是否属于自己
  if ("route_merchant".equals(currentUser.getRole())) {
   // 获取商家的merchantId
   THotelMerchant merchant = hotelMerchantMapper.selectOne(
           new QueryWrapper<THotelMerchant>().eq("user_id", currentUser.getUserId())
   );
   if (merchant == null) {
    return new Result<>(false, ERROR, "商家信息不存在");
   }

   // 校验路线的sellerId是否等于商家的merchantId
   if (!merchant.getMerchantId().equals(route.getSellerId())) {
    log.warn("商家[{}]尝试删除他人路线：路线ID={}，归属商家ID={}",
            merchant.getMerchantId(), routeId, route.getSellerId());
    return new Result<>(false, ERROR, "无权限删除该路线");
   }

   // 执行删除
   int delete = tTravelRouteMapper.deleteById(routeId);
   if (delete > 0) {
    log.info("商家[{}]删除自己的路线成功：路线ID={}", merchant.getMerchantId(), routeId);
    return new Result<>(true, OK, "删除成功");
   }
   log.error("商家[{}]删除自己的路线失败：路线ID={}", merchant.getMerchantId(), routeId);
   return new Result<>(false, ERROR, "删除失败");
  }

  // 5. 其他角色（如hotel_merchant）无权限
  log.warn("用户[{}]角色[{}]无删除路线权限", currentUser.getUserId(), currentUser.getRole());
  return new Result<>(false, ERROR, "无权限删除路线");
 }

 /**
  * 修改旅游路线
  * 1. 管理员：可修改任何路线的所有字段
  * 2. 旅游商家：仅可修改自己的路线，且不能修改sellerId（防止篡改归属）
  */
 @Override
 public Result<?> updateRoute(TTravelRoute tTravelRoute) {
  // 1. 校验路线ID是否存在
  Integer routeId = tTravelRoute.getRouteId();
  if (routeId == null) {
   return new Result<>(false, ERROR, "路线ID不能为空");
  }
  TTravelRoute oldRoute = tTravelRouteMapper.selectById(routeId);
  if (oldRoute == null) {
   log.warn("修改路线失败：路线ID={}不存在", routeId);
   return new Result<>(false, ERROR, "路线不存在");
  }
  // 2. 获取当前用户并校验权限
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false, ERROR, "用户未登录");
  }

  // 3. 校验必填字段（复用添加时的校验逻辑）
  if (!StringUtils.hasText(tTravelRoute.getRouteName())) {
   return new Result<>(false, ERROR, "线路名称不能为空");
  }
  if (tTravelRoute.getPrice() == null || tTravelRoute.getPrice().compareTo(BigDecimal.ZERO) < 0) {
   return new Result<>(false, ERROR, "价格不能为空且不能小于0");
  }
  // 可补充其他必填字段校验...
  // 4. 管理员修改逻辑：允许修改所有字段，更新时间
  if ("admin".equals(currentUser.getRole())) {
   tTravelRoute.setUpdateTime(new Date()); // 更新修改时间
   int update = tTravelRouteMapper.updateById(tTravelRoute);
   if (update > 0) {
    log.info("管理员[{}]修改路线成功：路线ID={}", currentUser.getUserId(), routeId);
    return new Result<>(true, OK, "修改成功");
   }
   log.error("管理员[{}]修改路线失败：路线ID={}", currentUser.getUserId(), routeId);
   return new Result<>(false, ERROR, "修改失败");
  }

  // 5. 旅游商家修改逻辑：仅可修改自己的路线，且禁止修改sellerId
  if ("route_merchant".equals(currentUser.getRole())) {
   // 获取商家的merchantId
   THotelMerchant merchant = hotelMerchantMapper.selectOne(
           new QueryWrapper<THotelMerchant>().eq("user_id", currentUser.getUserId())
   );
   if (merchant == null) {
    return new Result<>(false, ERROR, "商家信息不存在");
   }

   // 校验路线是否属于自己（sellerId == 商家merchantId）
   if (!merchant.getMerchantId().equals(oldRoute.getSellerId())) {
    log.warn("商家[{}]尝试修改他人路线：路线ID={}，归属商家ID={}",
            merchant.getMerchantId(), routeId, oldRoute.getSellerId());
    return new Result<>(false, ERROR, "无权限修改该路线");
   }

   // 强制重置sellerId（防止商家篡改归属）
   tTravelRoute.setSellerId(merchant.getMerchantId());
   // 更新修改时间
   tTravelRoute.setUpdateTime(new Date());
   // 执行修改
   int update = tTravelRouteMapper.updateById(tTravelRoute);
   if (update > 0) {
    log.info("商家[{}]修改自己的路线成功：路线ID={}", merchant.getMerchantId(), routeId);
    return new Result<>(true, OK, "修改成功");
   }
   log.error("商家[{}]修改自己的路线失败：路线ID={}", merchant.getMerchantId(), routeId);
   return new Result<>(false, ERROR, "修改失败");
  }

  // 6. 其他角色无权限
  log.warn("用户[{}]角色[{}]无修改路线权限", currentUser.getUserId(), currentUser.getRole());
  return new Result<>(false, ERROR, "无权限修改路线");
 }

 @Override
 public Result<?> updateStatus(Integer routeId, Integer status) {

  TTravelRoute oldRoute = tTravelRouteMapper.selectById(routeId);
  if (oldRoute == null) {
   log.warn("修改路线失败：路线ID={}不存在", routeId);
   return new Result<>(false, ERROR, "路线不存在");
  }
  // 2. 获取当前用户并校验权限
  TUser currentUser = getCurrentUser();
  if (currentUser == null) {
   return new Result<>(false, ERROR, "用户未登录");
  }
  if("admin".equals(currentUser.getRole())){
   oldRoute.setStatus(status);
   oldRoute.setUpdateTime(new Date());
   int update = tTravelRouteMapper.updateById(oldRoute);
   if (update > 0) {
    log.info("管理员[{}]修改路线成功：路线ID={}", currentUser.getUserId(), routeId);
    return new Result<>(true, OK, "修改成功");
   }
   log.error("管理员[{}]修改路线失败：路线ID={}", currentUser.getUserId(), routeId);
   return new Result<>(false, ERROR, "修改失败");
  }
  if("route_merchant".equals(currentUser.getRole())){
   // 获取商家的merchantId
   THotelMerchant merchant = hotelMerchantMapper.selectOne(
           new QueryWrapper<THotelMerchant>().eq("user_id", currentUser.getUserId())
   );
   if (merchant == null) {
    return new Result<>(false, ERROR, "商家信息不存在");
   }

   // 校验路线是否属于自己（sellerId == 商家merchantId）
   if (!merchant.getMerchantId().equals(oldRoute.getSellerId())) {
    log.warn("商家[{}]尝试修改他人路线：路线ID={}，归属商家ID={}",
            merchant.getMerchantId(), routeId, oldRoute.getSellerId());
    return new Result<>(false, ERROR, "无权限修改该路线");
   }
   oldRoute.setStatus(status);
   oldRoute.setUpdateTime(new Date());
   int update = tTravelRouteMapper.updateById(oldRoute);
   if (update > 0) {
    log.info("商家[{}]修改自己的路线成功：路线ID={}", merchant.getMerchantId(), routeId);
    return new Result<>(true, OK, "修改成功");
   }
   log.error("商家[{}]修改自己的路线失败：路线ID={}", merchant.getMerchantId(), routeId);
   return new Result<>(false, ERROR, "修改失败");
  }
  log.warn("用户[{}]角色[{}]无修改路线权限", currentUser.getUserId(), currentUser.getRole());
  return new Result<>(false, ERROR, "无权限修改路线");
 }

 @Override
 public Result<?> getDetail(Integer travelId) {
  TTravelRoute travelRoute = tTravelRouteMapper.selectById(travelId);
  if(travelRoute == null){
   return new Result<>(false, ERROR, "旅游线路不存在");
  }
  return new Result<>(true, OK, "查询成功",travelRoute);
 }

 /**
  * 处理管理员添加线路操作
  */
 private Result<?> handleAdminOperation(TTravelRoute route, TUser admin) {
  // 管理员可以选择平台自营(不设置sellerId)或指定商家
  int insert = tTravelRouteMapper.insert(route);
  if (insert > 0) {
   log.info("管理员[{}]添加旅游线路成功，线路ID：{}", admin.getUserId(), route.getRouteId());
   return new Result<>(true, OK, "添加成功");
  }
  log.error("管理员[{}]添加旅游线路失败", admin.getUserId());
  return new Result<>(false, ERROR, "添加失败");
 }

 /**
  * 处理旅游商家添加线路操作
  */
 private Result<?> handleRouteMerchantOperation(TTravelRoute route, TUser merchantUser) {
  // 查询商家信息
  THotelMerchant merchant = hotelMerchantMapper.selectOne(
          new QueryWrapper<THotelMerchant>().eq("user_id", merchantUser.getUserId())
  );

  if (merchant == null) {
   log.error("旅游商家[{}]信息不存在", merchantUser.getUserId());
   return new Result<>(false, ERROR, "商家信息不存在，请先完成商家注册");
  }

  // 校验商家状态是否正常
  if (merchant.getStatus() != 1) {
   log.warn("旅游商家[{}]状态异常，无法添加线路", merchantUser.getUserId());
   return new Result<>(false, ERROR, "商家状态异常，无法添加线路");
  }

  // 自动关联当前商家
  route.setSellerId(merchant.getMerchantId());

  // 执行添加操作
  int insert = tTravelRouteMapper.insert(route);
  if (insert > 0) {
   log.info("旅游商家[{}]添加线路成功，线路ID：{}", merchant.getMerchantId(), route.getRouteId());
   return new Result<>(true, OK, "添加成功");
  }

  log.error("旅游商家[{}]添加线路失败", merchant.getMerchantId());
  return new Result<>(false, ERROR, "添加失败");
 }

 private TUser getCurrentUser() {
  String username = SecurityUtil.getCurrentUsername();
  return userMapper.getUserByName(username);
 }
}

package com.ppn.bishe.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.THotel;
import com.ppn.bishe.entity.THotelFacility;
import com.ppn.bishe.entity.THotelMerchant;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.THotelFacilityMapper;
import com.ppn.bishe.mapper.THotelMapper;
import com.ppn.bishe.mapper.THotelMerchantMapper;
import com.ppn.bishe.mapper.TUserMapper;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.HotelService;
import com.ppn.bishe.utils.CacheService;
import com.ppn.bishe.vo.HotelFacilityVO;
import com.ppn.bishe.vo.HotelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.ppn.bishe.common.RedisConstant.HOTEL_PAGE_KEY;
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
public class HotelServiceImpl implements HotelService {
 @Autowired
 private THotelMapper hotelMapper;

 @Autowired
 private TUserMapper tUserMapper;

 @Autowired
 private THotelMerchantMapper tHotelMerchantMapper;

 @Autowired
 private StringRedisTemplate stringRedisTemplate;

 @Autowired
 private CacheService cacheService;

 @Autowired
 private THotelFacilityMapper tHotelFacilityMapper;
 @Override
 public Result<?> getAllHotel() {
  List<THotel> list = hotelMapper.selectList(null);
  return new Result<>(true, OK, "查询成功", list);
 }

 /**
  * 新增酒店核心逻辑
  * 1. 区分Admin/酒店商家角色，获取合法的merchantId
  * 2. 校验商家是否存在（避免无效关联）
  * 3. VO转实体，插入t_hotel表
  */
 @Override
 @Transactional(rollbackFor = Exception.class) // 事务保证：插入失败回滚
 public Result<?> addHotel(HotelVO hotelVO) {
  // 1. 获取当前登录用户信息（用户名从Security上下文获取）
  String currentUsername = SecurityUtil.getCurrentUsername();
  TUser currentUser = tUserMapper.getUserByName(currentUsername);
  if (currentUser == null) {
   log.error("新增酒店失败：当前登录用户[{}]不存在", currentUsername);
   return new Result<>(false, StatusCode.ERROR, "当前登录用户异常，请重新登录");
  }

  Integer merchantId; // 最终要关联的商家ID
  String role = currentUser.getRole().toString();

  // 2. 区分角色处理merchantId
  if ("admin".equals(role)) {
   // 2.1 Admin角色：需前端传递merchantId，且需校验商家存在
   merchantId = hotelVO.getMerchantId();
   if (merchantId == null) {
    return new Result<>(false, StatusCode.ERROR, "Admin新增酒店需指定商家ID（merchantId）");
   }
   // 校验商家是否存在
   THotelMerchant merchant = tHotelMerchantMapper.selectByPrimaryKey(merchantId);
   if (merchant == null) {
    log.error("新增酒店失败：商家ID[{}]不存在", merchantId);
    return new Result<>(false, StatusCode.ERROR, "指定的商家不存在，请检查商家ID");
   }
   // 校验商家状态（仅允许给营业中的商家加酒店）
   if (merchant.getStatus() != 1) {
    return new Result<>(false, StatusCode.ERROR, "该商家已停业，无法新增酒店");
   }

  } else if ("hotel_merchant".equals(role)) {
   // 2.2 酒店商家角色：merchantId从当前用户关联的商家获取，无需前端传
   THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(currentUser.getUserId());
   if (merchant == null) {
    log.error("新增酒店失败：酒店商家[{}]未关联商家信息", currentUsername);
    return new Result<>(false, StatusCode.ERROR, "您的账号未关联商家信息，请联系Admin处理");
   }
   merchantId = merchant.getMerchantId();
   // 强制覆盖VO中的merchantId（防止前端恶意传其他商家ID）
   hotelVO.setMerchantId(merchantId);

  } else {
   // 其他角色（如普通用户）：虽有@PreAuthorize控制，仍加兜底
   log.error("新增酒店失败：角色[{}]无权限", role);
   return new Result<>(false, StatusCode.ERROR, "无新增酒店权限");
  }

  // 3. VO转THotel实体（映射t_hotel表字段）
  THotel tHotel = new THotel();
  tHotel.setHotelName(hotelVO.getHotelName());
  tHotel.setMerchantId(merchantId);
  tHotel.setAddress(hotelVO.getAddress());
  tHotel.setLatitude(hotelVO.getLatitude());
  tHotel.setLongitude(hotelVO.getLongitude());
  tHotel.setPhone(hotelVO.getPhone());
  tHotel.setCoverImg(hotelVO.getCoverImg());
  tHotel.setDetailDesc(hotelVO.getDetailDesc());
  tHotel.setPrice(hotelVO.getPrice());
  tHotel.setStarLevel(hotelVO.getStarLevel());
  // 后端自动生成字段
  tHotel.setStatus(1); // 默认为1-营业状态
  tHotel.setCreateTime(LocalDateTime.now());
  tHotel.setUpdateTime(LocalDateTime.now());

  // 4. 插入t_hotel表
  int insertCount = hotelMapper.insertSelective(tHotel);
  if (insertCount <= 0) {
   log.error("新增酒店失败：插入数据库失败，VO={}", hotelVO);
   return new Result<>(false, StatusCode.ERROR, "酒店信息插入失败，请重试");
  }

  // 5. 返回成功结果（携带新增酒店ID）
  log.info("新增酒店成功：酒店ID[{}]，商家ID[{}]，操作人[{}]",
          tHotel.getHotelId(), merchantId, currentUsername);
  // 新增酒店中调用（addHotel 方法末尾）
  cacheService.clearHotelPageCacheAsync()
          .whenComplete((unused, throwable) -> {
           if (throwable != null) {
            log.error("新增酒店后清除缓存异步执行失败", throwable);
           }
          });
  return new Result<>(true, StatusCode.OK, "酒店新增成功", tHotel.getHotelId());
 }


 @Override
 public Result<?> getAllMerchant() {
  List<THotelMerchant> status = tHotelMerchantMapper.selectList(new QueryWrapper<THotelMerchant>().ge("status", 1));

  return new Result<>(true, OK, "查询成功", status);
 }

 @Override
 public Result<?> editHotel(THotel tHotel) {
  THotel existingHotel = hotelMapper.selectById(tHotel.getHotelId());
  if(existingHotel== null){
   return new Result<>(false, StatusCode.ERROR, "该酒店不存在");
  }
  String currentUsername = SecurityUtil.getCurrentUsername();
  TUser currentUser = tUserMapper.getUserByName(currentUsername);
  //管理员修改酒店信息，可以指定商家ID
  if ("admin".equals(currentUser.getRole().toString())) {
   // 校验目标商家是否存在（如果修改了商家ID）
   if (tHotel.getMerchantId() != null && !tHotel.getMerchantId().equals(existingHotel.getMerchantId())) {
    THotelMerchant merchant = tHotelMerchantMapper.selectByPrimaryKey(tHotel.getMerchantId());
    if (Objects.isNull(merchant)) {
     return new Result<>(false, StatusCode.ERROR,"指定的商家不存在");
    }
   }
   // 执行更新
   tHotel.setUpdateTime(null); // 由数据库自动维护更新时间
   int rows = hotelMapper.updateByPrimaryKeySelective(tHotel);
   cacheService.clearHotelPageCacheAsync();
   return rows > 0 ? new Result<>(true, StatusCode.OK,"酒店信息编辑成功") : new Result<>(false, StatusCode.ERROR,"编辑失败，请重试");
  }

  // 3.2 商家角色：只能修改自己名下的酒店，且不能修改商家ID
  else if ("hotel_merchant".equals(currentUser.getRole().toString())) {
   // 获取商家ID（商家用户关联的merchant_id）
   THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(currentUser.getUserId());
   if (Objects.isNull(merchant)) {
    return new Result<>(false, StatusCode.ERROR,"当前商家信息未完善，无法操作");
   }
   Integer merchantId = merchant.getMerchantId();

   // 校验是否为自己的酒店
   if (!existingHotel.getMerchantId().equals(merchantId)) {
    return new Result<>(false, StatusCode.ERROR,"没有权限编辑该酒店");
   }

   // 强制清除商家ID修改（防止越权）
   tHotel.setMerchantId(null);
   // 执行更新
   tHotel.setUpdateTime(null); // 由数据库自动维护更新时间
   int rows = hotelMapper.updateByPrimaryKeySelective(tHotel);

   cacheService.clearHotelPageCacheAsync()
           .whenComplete((unused, throwable) -> {
            if (throwable != null) {
             log.error("编辑酒店后清除缓存异步执行失败", throwable);
            }
           });
   return rows > 0 ? new Result<>(true, StatusCode.OK,"酒店信息编辑成功") : new Result<>(false, StatusCode.ERROR,"编辑失败，请重试");
  }

  // 4. 其他角色（理论上不会进入，因为有@PreAuthorize控制）
  else {
   return new Result<>(false, StatusCode.ERROR,"没有编辑酒店的权限");
  }
 }

 @Override
 public Result<?> queryByPage(Integer pageNum, Integer pageSize, String key) {
   //先从redis中寻找缓存
   String cacheKey = getCacheKey(pageNum, pageSize, key);
   try {
    String cacheValue = stringRedisTemplate.opsForValue().get(cacheKey);
    if(StringUtils.hasText(cacheValue)){
     return new Result<>(true, StatusCode.OK, "查询成功", JSON.parseObject(cacheValue, PageResult.class));
    }

    Long count = hotelMapper.countByCondition(key);
    Integer offset = (pageNum - 1) * pageSize;
    List<THotel> list = hotelMapper.selectByPage(offset, pageSize, key);
    PageResult pageResult = new PageResult<>(count, list);
    stringRedisTemplate.opsForValue().set(cacheKey,JSON.toJSONString(pageResult), 30L, TimeUnit.MINUTES);
    return new Result<>(true, StatusCode.OK, "查询成功", pageResult);
   }catch (Exception e){
    throw new RuntimeException("获取酒店信息失败");
   }

 }

 /**
  * 删除酒店
  * - 管理员：可删除所有酒店（需先校验无未完成订单）
  * - 商家：仅可删除自己名下的酒店（需校验权限+无未完成订单）
  */
 @Override
 @Transactional(rollbackFor = Exception.class) // 事务保证：校验+删除原子性
 public Result<?> deleteHotel(Integer hotelId) {
  try {
   // 1. 获取当前登录用户，校验用户有效性
   String currentUsername = SecurityUtil.getCurrentUsername();
   TUser currentUser = tUserMapper.getUserByName(currentUsername);
   if (currentUser == null) {
    log.error("删除酒店失败：当前登录用户[{}]不存在", currentUsername);
    return new Result<>(false, StatusCode.ERROR, "当前登录用户异常，请重新登录");
   }
   String role = currentUser.getRole().toString();

   // 2. 校验酒店是否存在
   THotel hotel = hotelMapper.selectById(hotelId);
   if (hotel == null) {
    log.error("删除酒店失败：酒店ID[{}]不存在", hotelId);
    return new Result<>(false, StatusCode.ERROR, "该酒店不存在或已被删除");
   }

   // 3. 权限校验：区分角色控制删除范围
   if ("hotel_merchant".equals(role)) {
    // 3.1 商家角色：仅能删除自己名下的酒店
    // 第一步：获取商家关联的merchantId
    THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(currentUser.getUserId());
    if (merchant == null) {
     return new Result<>(false, StatusCode.ERROR, "您的账号未关联商家信息，无法删除酒店");
    }
    // 第二步：校验酒店是否属于当前商家
    if (!hotel.getMerchantId().equals(merchant.getMerchantId())) {
     log.error("商家[{}]尝试删除非自己的酒店：酒店ID[{}]，商家ID[{}]",
             currentUsername, hotelId, merchant.getMerchantId());
     return new Result<>(false, StatusCode.ERROR, "无权限删除其他商家的酒店");
    }
   }
   // 管理员角色：无需额外权限校验（可删除所有酒店）

   // 4. 校验酒店是否有关联的未完成订单（避免删除有在途业务的酒店）
   Integer unfinishedOrderCount = hotelMapper.countUnfinishedOrdersByHotelId(hotelId);
   if (unfinishedOrderCount > 0) {
    log.error("删除酒店失败：酒店ID[{}]存在{}个未完成订单", hotelId, unfinishedOrderCount);
    return new Result<>(false, StatusCode.ERROR, "该酒店存在未完成订单，无法删除");
   }

   // 5. 执行删除（外键级联删除：设施、图片会自动删除，订单已校验无未完成）
   int deleteCount = hotelMapper.deleteById(hotelId);
   if (deleteCount <= 0) {
    log.error("删除酒店失败：数据库执行删除操作返回0行影响");
    return new Result<>(false, StatusCode.ERROR, "酒店删除失败，请重试");
   }

   // 6. 删除成功后，异步清理缓存（保持缓存一致性）
   cacheService.clearHotelPageCacheAsync()
           .whenComplete((unused, throwable) -> {
            if (throwable != null) {
             log.error("删除酒店后清除缓存异步执行失败", throwable);
            }
           });

   log.info("删除酒店成功：酒店ID[{}]，操作人[{}]，角色[{}]",
           hotelId, currentUsername, role);
   return new Result<>(true, StatusCode.OK, "酒店删除成功");

  } catch (Exception e) {
   log.error("删除酒店异常：酒店ID[{}]", hotelId, e);
   return new Result<>(false, StatusCode.ERROR, "删除酒店时发生异常，请联系管理员");
  }
 }

 @Override
 public Result<?> getHotelFacility(Integer id) {
  if (id == null) {
   return new Result<>(false, StatusCode.ERROR, "参数错误");
  }
  if (id <= 0) {
   return new Result<>(false, StatusCode.ERROR, "参数错误");
  }
  if (hotelMapper.selectById(id) == null) {
   return new Result<>(false, StatusCode.ERROR, "酒店不存在");
  }
  List<THotelFacility> list = tHotelFacilityMapper.selectList(new QueryWrapper<THotelFacility>().eq("hotel_id", id));
  return new Result<>(true, StatusCode.OK, "查询成功", list);
 }

 /**
  * 新增酒店设施
  * - 管理员：可给任意酒店添加设施
  * - 商家：仅可给自己名下的酒店添加设施
  */
 @Override
 @Transactional(rollbackFor = Exception.class) // 事务保障：新增失败回滚
 public Result<?> addHotelFacility(HotelFacilityVO hotelFacilityVO) {
  try {
   // 1. 获取当前登录用户，基础身份校验
   String currentUsername = SecurityUtil.getCurrentUsername();
   TUser currentUser = tUserMapper.getUserByName(currentUsername);
   if (currentUser == null) {
    log.error("新增酒店设施失败：当前登录用户[{}]不存在", currentUsername);
    return new Result<>(false, StatusCode.ERROR, "当前登录用户异常，请重新登录");
   }
   String role = currentUser.getRole().toString();
   Integer hotelId = hotelFacilityVO.getHotelId();

   // 2. 校验关联的酒店是否存在
   THotel hotel = hotelMapper.selectById(hotelId);
   if (hotel == null) {
    log.error("新增酒店设施失败：酒店ID[{}]不存在", hotelId);
    return new Result<>(false, StatusCode.ERROR, "关联的酒店不存在或已被删除");
   }

   // 3. 权限校验：商家仅能操作自己的酒店
   if ("hotel_merchant".equals(role)) {
    // 3.1 获取商家关联的merchantId
    THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(currentUser.getUserId());
    if (merchant == null) {
     return new Result<>(false, StatusCode.ERROR, "您的账号未关联商家信息，无法添加设施");
    }
    // 3.2 校验酒店是否属于当前商家
    if (!hotel.getMerchantId().equals(merchant.getMerchantId())) {
     log.warn("商家[{}]尝试给非自己的酒店添加设施：酒店ID[{}]", currentUsername, hotelId);
     return new Result<>(false, StatusCode.ERROR, "无权限给其他商家的酒店添加设施");
    }
   }
   // 管理员角色：无需额外权限校验

   // 4. VO转实体（映射t_hotel_facility表）
   THotelFacility facility = new THotelFacility();
   BeanUtils.copyProperties(hotelFacilityVO, facility);
   // 补充后端默认值（避免前端传空）
   facility.setCreateTime(LocalDateTime.now());


   // 5. 插入数据库
   int insertCount = tHotelFacilityMapper.insert(facility);
   if (insertCount <= 0) {
    log.error("新增酒店设施失败：插入数据库失败，VO={}", hotelFacilityVO);
    return new Result<>(false, StatusCode.ERROR, "设施添加失败，请重试");
   }



   log.info("新增酒店设施成功：设施ID[{}]，酒店ID[{}]，操作人[{}]",
           facility.getFacilityId(), hotelId, currentUsername);

   return new Result<>(true, StatusCode.OK, "酒店设施添加成功", facility.getFacilityId());

  } catch (Exception e) {
   log.error("新增酒店设施异常：VO={}", hotelFacilityVO, e);
   return new Result<>(false, StatusCode.ERROR, "添加设施时发生异常，请联系管理员");
  }
 }

 @Override
 public Result<?> deleteHotelFacility(Integer id) {
  try {
   // 1. 参数校验
   if (id == null || id <= 0) {
    return new Result<>(false, StatusCode.ERROR, "参数错误：设施ID必须为正整数");
   }

   // 2. 获取当前用户，基础校验
   String currentUsername = SecurityUtil.getCurrentUsername();
   TUser user = tUserMapper.getUserByName(currentUsername);
   if (user == null) {
    log.error("删除设施失败：当前登录用户[{}]不存在", currentUsername);
    return new Result<>(false, StatusCode.ERROR, "当前登录用户异常，请重新登录");
   }

   // 3. 校验设施是否存在，获取设施关联的酒店ID
   THotelFacility facility = tHotelFacilityMapper.selectById(id);
   if (facility == null) {
    return new Result<>(false, StatusCode.ERROR, "设施不存在或已被删除");
   }
   Integer hotelId = facility.getHotelId(); // 设施所属酒店ID

   // 4. Admin角色：直接删除，无需后续校验
   if ("admin".equals(user.getRole().toString())) {
    tHotelFacilityMapper.deleteById(id);
    log.info("Admin删除设施成功：设施ID[{}]，操作人[{}]", id, currentUsername);
    return new Result<>(true, StatusCode.OK, "删除成功");
   }

   // 5. 非Admin角色：仅允许酒店商家操作，先校验角色
   if (!"hotel_merchant".equals(user.getRole().toString())) {
    return new Result<>(false, StatusCode.ERROR, "无此权限");
   }

   // 6. 商家角色：校验商家信息及权限（设施所属酒店是否属于当前商家）
   THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(user.getUserId());
   if (merchant == null) {
    return new Result<>(false, StatusCode.ERROR, "您的账号未关联商家信息，无权限操作");
   }
   // 关键修正：通过设施的hotelId查酒店，再对比酒店的merchantId与当前商家ID
   THotel hotel = hotelMapper.selectById(hotelId);
   if (!merchant.getMerchantId().equals(hotel.getMerchantId())) {
    log.warn("商家[{}]尝试删除非自己的设施：设施ID[{}]，酒店ID[{}]",
            currentUsername, id, hotelId);
    return new Result<>(false, StatusCode.ERROR, "无此权限（仅能删除自己酒店的设施）");
   }

   // 7. 商家权限通过，执行删除
   tHotelFacilityMapper.deleteById(id);
   // 清理对应酒店的详情缓存
   log.info("商家删除设施成功：设施ID[{}]，商家ID[{}]，操作人[{}]",
           id, merchant.getMerchantId(), currentUsername);

   return new Result<>(true, StatusCode.OK, "删除成功");

  } catch (Exception e) {
   log.error("删除设施异常：设施ID[{}]", id, e);
   return new Result<>(false, StatusCode.ERROR, "删除失败，请重试");
  }
 }

 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> editHotelFacility(HotelFacilityVO hotelFacilityVO) {
  try {
   // 1. 参数校验（设施ID和酒店ID必传且为正整数）
   Integer facilityId = hotelFacilityVO.getFacilityId();
   Integer hotelId = hotelFacilityVO.getHotelId();
   if (facilityId == null || facilityId <= 0 || hotelId == null || hotelId <= 0) {
    return new Result<>(false, StatusCode.ERROR, "参数错误：设施ID和酒店ID必须为正整数");
   }

   // 2. 获取当前登录用户，基础身份校验
   String currentUsername = SecurityUtil.getCurrentUsername();
   TUser currentUser = tUserMapper.getUserByName(currentUsername);
   if (currentUser == null) {
    log.error("编辑酒店设施失败：当前登录用户[{}]不存在", currentUsername);
    return new Result<>(false, StatusCode.ERROR, "当前登录用户异常，请重新登录");
   }
   String role = currentUser.getRole().toString();

   // 3. 校验设施是否存在，且与传入的酒店ID匹配（防止篡改）
   THotelFacility existingFacility = tHotelFacilityMapper.selectById(facilityId);
   if (existingFacility == null) {
    return new Result<>(false, StatusCode.ERROR, "该设施不存在或已被删除");
   }
   if (!existingFacility.getHotelId().equals(hotelId)) {
    log.warn("用户[{}]尝试篡改设施关联的酒店：设施ID[{}]，传入酒店ID[{}]，实际酒店ID[{}]",
            currentUsername, facilityId, hotelId, existingFacility.getHotelId());
    return new Result<>(false, StatusCode.ERROR, "参数异常：设施与酒店不匹配");
   }

   // 4. 校验酒店是否存在
   THotel hotel = hotelMapper.selectById(hotelId);
   if (hotel == null) {
    return new Result<>(false, StatusCode.ERROR, "关联的酒店不存在或已被删除");
   }

   // 5. 权限校验：商家仅能编辑自己酒店的设施
   if ("hotel_merchant".equals(role)) {
    THotelMerchant merchant = tHotelMerchantMapper.selectByUserId(currentUser.getUserId());
    if (merchant == null) {
     return new Result<>(false, StatusCode.ERROR, "您的账号未关联商家信息，无法编辑设施");
    }
    if (!hotel.getMerchantId().equals(merchant.getMerchantId())) {
     log.warn("商家[{}]尝试编辑非自己的酒店设施：设施ID[{}]，酒店ID[{}]",
             currentUsername, facilityId, hotelId);
     return new Result<>(false, StatusCode.ERROR, "无权限编辑其他商家的酒店设施");
    }
   }
   // Admin角色：无需额外权限校验

   // 6. 封装更新数据（仅更新允许修改的字段）
   THotelFacility updateFacility = new THotelFacility();
   updateFacility.setFacilityId(facilityId); // 定位要更新的设施
   updateFacility.setFacilityName(hotelFacilityVO.getFacilityName()); // 设施名称（允许修改）
   updateFacility.setFacilityDesc(hotelFacilityVO.getFacilityDesc()); // 描述（允许修改）
   updateFacility.setFacilityImg(hotelFacilityVO.getFacilityImg()); // 图片（允许修改）


   // 7. 执行更新
   int updateCount = tHotelFacilityMapper.updateByPrimaryKeySelective(updateFacility);
   if (updateCount <= 0) {
    log.error("编辑酒店设施失败：设施ID[{}]，更新数据库返回0行影响", facilityId);
    return new Result<>(false, StatusCode.ERROR, "设施编辑失败，请重试");
   }


   log.info("编辑酒店设施成功：设施ID[{}]，酒店ID[{}]，操作人[{}]",
           facilityId, hotelId, currentUsername);

   return new Result<>(true, StatusCode.OK, "酒店设施编辑成功");

  } catch (Exception e) {
   log.error("编辑酒店设施异常：VO={}", hotelFacilityVO, e);
   return new Result<>(false, StatusCode.ERROR, "编辑设施时发生异常，请联系管理员");
  }
 }

 @Override
 public Result<?> getDetail(Integer hotelId) {
  THotel hotel = hotelMapper.selectById(hotelId);
  if (hotel == null) {
   return new Result<>(false, ERROR, "查询失败");
  }
  return new Result<>(true, OK, "查询成功", hotel);
 }

 @Override
 public Result<?> queryMerchantHotelPage(Integer pageNum, Integer pageSize, String key) {
  TUser currentUser = tUserMapper.getUserByName(SecurityUtil.getCurrentUsername());
  THotelMerchant merchant = tHotelMerchantMapper.selectOne(new QueryWrapper<THotelMerchant>()
          .eq("user_id", currentUser.getUserId()));
  if (merchant == null) {
   return new Result<>(false, ERROR, "商家信息不存在");
  }
  Integer offset = (pageNum - 1) * pageSize;
  List<THotel> list = hotelMapper.selectByMerchantId(merchant.getMerchantId(),offset,pageSize, key);
  Long count = hotelMapper.countByMerchantId(merchant.getMerchantId(), key);
  PageResult pageResult = new PageResult<>(count, list);
  return new Result<>(true, OK, "查询成功", pageResult);
 }


 private String getCacheKey(Integer pageNum, Integer pageSize, String key) {
  return String.format("%s:%d:%d:%s",
          HOTEL_PAGE_KEY,
          pageNum,
          pageSize,
          StringUtils.hasText(key) ? key : "");
 }
}

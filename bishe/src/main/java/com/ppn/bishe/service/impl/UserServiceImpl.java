package com.ppn.bishe.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.dto.UserDTO;
import com.ppn.bishe.entity.THotelMerchant;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.THotelMerchantMapper;
import com.ppn.bishe.mapper.TUserMapper;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.UserService;
import com.ppn.bishe.vo.UserInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.ppn.bishe.common.StatusCode.ERROR;
import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/9
 */
@Service
public class UserServiceImpl  implements UserService {
 @Autowired
 private TUserMapper userMapper;

 @Autowired
 private THotelMerchantMapper hotelMerchantMapper;


 private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
 @Override
 public TUser getUserByName(String username) {
  return userMapper.getUserByName(username);
 }

 @Override
 @Transactional
 public Result<?> register(String username, String password, String role, String phone, String merchantName, String contactPerson) {
  // 1. 检查用户是否已存在
  TUser existingUser = userMapper.getUserByName(username);
  if (existingUser != null) {
   return new Result<>(false, ERROR, "用户名已存在");
  }
  TUser tUser = userMapper.selectByPhone(phone);
  if(tUser != null){
   return new Result<>(false, ERROR, "手机号已存在");
  }
  // 2. 创建新用户对象
  TUser newUser = new TUser();
  newUser.setUsername(username);
  newUser.setPassword(passwordEncoder.encode(password)); // 密码加密存储
  newUser.setPhone(phone); // 手机号存入用户表
  // 3. 根据角色类型处理不同注册逻辑
  if ("user".equals(role)) {
   // 普通用户注册
   newUser.setRole("user");
   newUser.setStatus(1); // 普通用户默认启用

   userMapper.insert(newUser);
   return new Result<>(true, OK, "普通用户注册成功");

  } else if ("hotel_merchant".equals(role) || "travel_merchant".equals(role)) {
   // 酒店商家注册 - 验证商家必填信息
   if (merchantName == null || phone == null || contactPerson == null) {
    return new Result<>(false, ERROR, "商家信息不完整，请补充必填项");
   }
   // 3.1 保存用户表记录(状态为待审核)
   newUser.setRole(role);
   newUser.setStatus(0); // 商家默认待审核
   userMapper.insert(newUser);
   // 3.2 保存酒店商家表记录(关联用户ID)
   THotelMerchant merchant = new THotelMerchant();
   merchant.setUserId(newUser.getUserId()); // 获取自增的用户ID
   merchant.setMerchantName(merchantName);
   merchant.setContactPhone(phone);
   merchant.setContactPerson(contactPerson);
   merchant.setStatus(0); // 商家状态同步为待审核
   // 如需其他字段(如营业执照等)可在此补充
   hotelMerchantMapper.insert(merchant);
   return new Result<>(true, OK, "商家注册成功，请等待管理员审核");

  } else {
   return new Result<>(false, ERROR, "角色类型错误");
  }
 }

 @Override
 public Result<?> findAll() {
  List<TUser> list = userMapper.selectList(null);
  return new Result<>(true, OK, "查询成功", list);
 }



 @Override
 public Result<?> getMySelf() {
  UserDTO userDTO = BeanUtil.copyProperties(getCurrentUser(), UserDTO.class);
  return new Result<>(true, OK, "查询成功", userDTO);
 }

 @Override
 public Result<?> updateAvatar(String avatar) {
  TUser user = getCurrentUser();
  user.setAvatar(avatar);
  int i = userMapper.updateAvatar(user);
  if(i <= 0){
   return new Result<>(false, ERROR, "头像更新失败！");
  }
  return new Result<>(true, OK, "头像更新成功！");
 }

 @Override
 public Result<?> updatePwd(Map<String, String> claims) {
  String oldPwd = claims.get("oldPwd");
  String newPwd = claims.get("newPwd");
  String rePwd = claims.get("rePwd");
  String username = SecurityUtil.getCurrentUsername();
  if(!StringUtils.hasText(oldPwd) || !StringUtils.hasText(newPwd) ||
          !StringUtils.hasText(rePwd)){
   return new Result<>(false, StatusCode.ERROR, "请输入正确的参数");
  }
  if(!newPwd.equals(rePwd)){
   return new Result<>(false, StatusCode.ERROR, "两次输入的密码不一致");
  }
  if(oldPwd.equals(newPwd)){
   return new Result<>(false, StatusCode.ERROR, "新密码不能与旧密码一致");
  }
  try{
   TUser user =userMapper.getUserByName(username);
   if(user == null){
    return new Result<>(false, ERROR, "用户不存在");
   }
   PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
   boolean matches = passwordEncoder.matches(oldPwd, user.getPassword());
   if(!matches){
    return new Result<>(false, ERROR, "旧密码输入错误");
   }
   user.setPassword(passwordEncoder.encode(newPwd));
   userMapper.updatePassword(user);
   return new Result<>(true, OK, "修改密码成功");

  }catch (Exception e){
   throw new RuntimeException("密码修改失败");
  }

 }

 @Override
 public Result<?> edit(UserInfoVO userInfoDTO) {
  TUser user = getCurrentUser();
  user.setNickname(userInfoDTO.getNickname() != null ? userInfoDTO.getNickname() : user.getNickname());
  user.setEmail(userInfoDTO.getEmail() != null ? userInfoDTO.getEmail() : user.getEmail());
  user.setPhone(userInfoDTO.getPhone() != null ? userInfoDTO.getPhone() : user.getPhone());
  TUser user1 = userMapper.selectByPhone(user.getPhone());
  if(user1 != null && user1.getUserId() != user.getUserId()){
   return new Result<>(false, ERROR, "手机号已存在");
  }
  int i = userMapper.updateUserInfo(user);
  if(i <= 0){
   return new Result<>(false, ERROR, "修改信息失败");
  }
  return new Result<>(true, OK, "修改信息成功");
 }

 @Override
 public PageResult<TUser> findByPage(Integer pageNum, Integer pageSize,
                                     String key, String role, String time, String id) {
  // 1. 计算分页偏移量（pageNum从1开始）
  int offset = (pageNum - 1) * pageSize;

  // 2. 构建查询条件（用于总条数和分页数据）
  Map<String, Object> params = new HashMap<>();
  params.put("key", key);          // 模糊查询关键字
  params.put("role", role);        // 角色筛选
  params.put("offset", offset);    // 分页偏移量
  params.put("pageSize", pageSize);// 每页条数

  // 3. 构建排序条件（优先级：id排序 > 时间排序）
  StringBuilder orderBy = new StringBuilder();
  if (StringUtils.hasText(id)) {
   // ID排序（只允许asc/desc，防止SQL注入）
   String idSort = "asc".equalsIgnoreCase(id) ? "asc" : "desc";
   orderBy.append("user_id ").append(idSort);
  } else if (StringUtils.hasText(time)) {
   // 时间排序（只允许asc/desc）
   String timeSort = "asc".equalsIgnoreCase(time) ? "asc" : "desc";
   orderBy.append("create_time ").append(timeSort);
  } else {
   // 默认排序：按创建时间降序
   orderBy.append("create_time desc");
  }
  params.put("orderBy", orderBy.toString());

  // 4. 查询总条数
  Long total = userMapper.countByCondition(params);

  // 5. 查询当前页数据
  List<TUser> data = userMapper.selectByPage(params);

  // 6. 封装自定义分页结果
  PageResult<TUser> pageResult = new PageResult<>(total,data);

  return pageResult;
 }

 @Override
 public Result<?> getDetail(Integer id) {
  TUser user = userMapper.selectByPrimaryKey(id);
  if(user != null){
   UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
   return new Result<>(true, OK, "查询成功", userDTO);
  }
  return new Result<>(false, ERROR, "用户不存在");
 }

 @Override
 @Transactional  // 事务注解：确保用户表和商家表更新同时成功/失败
 public Result<?> updateStatus(Integer id, Integer status) {
  // 1. 参数校验：状态值必须是合法的（激活/禁用）
  if (status != 0 && status != 1) {
   return new Result<>(false, StatusCode.ERROR, "状态值无效，仅支持激活(1)或禁用(0)");
  }

  // 2. 查询用户是否存在
  TUser user = userMapper.selectByPrimaryKey(id);
  if (user == null) {
   return new Result<>(false, StatusCode.ERROR, "用户不存在");
  }

  // 3. 处理酒店商家：同步更新商家表状态
  if ("hotel_merchant".equals(user.getRole())) {
   // 3.1 查询该用户关联的商家记录
   THotelMerchant merchant = hotelMerchantMapper.selectByUserId(id);
   if (merchant == null) {
    // 商家用户却没有关联的商家记录，属于数据异常
    throw new RuntimeException("酒店商家数据异常，未找到关联的商家信息");
   }

   // 3.2 同步商家状态（与用户状态保持一致）
   merchant.setStatus(status);
   merchant.setUpdateTime(new Date());
   int merchantUpdateCount = hotelMerchantMapper.updateByPrimaryKeySelective(merchant);
   if (merchantUpdateCount <= 0) {
    // 商家表更新失败，触发事务回滚
    throw new RuntimeException("商家状态更新失败");
   }
  }

  // 4. 更新用户表状态
  user.setStatus(status);
  user.setUpdateTime(new Date());
  int userUpdateCount = userMapper.updateByPrimaryKeySelective(user);
  if (userUpdateCount <= 0) {
   return new Result<>(false, StatusCode.ERROR, "用户状态更新失败");
  }

  // 5. 返回成功信息（区分用户类型）
  String message = "hotel_merchant".equals(user.getRole())
          ? "用户及商家资格状态更新成功"
          : "用户状态更新成功";
  return new Result<>(true, StatusCode.OK, message);
 }

 @Override
 public Result<?> delete(Integer id) {
  TUser user = userMapper.selectByPrimaryKey(id);
  if(user != null){
   int i = userMapper.deleteByPrimaryKey(id);
   if(i > 0){
    return new Result<>(true, OK, "删除成功");
   }
  }
  return new Result<>(false, ERROR, "用户不存在");
 }

 @Override
 public Result<?> resetPwd(Integer id) {
  TUser user = userMapper.selectByPrimaryKey(id);
  if(user != null){
   user.setPassword(passwordEncoder.encode("123456"));
   int i = userMapper.updateByPrimaryKeySelective(user);
   if(i > 0){
    return new Result<>(true, OK, "重置密码成功");
   }
  }
  return new Result<>(false, ERROR, "用户不存在");
 }

 @Override
 public TUser getUserById(Integer userId) {
  return userMapper.selectByPrimaryKey(userId);
 }

 @Override
 public Result<?> getAllAdmin() {
  List<TUser> admins = userMapper.selectList(new QueryWrapper<TUser>().eq("role", "admin"));
  return new Result<>(true, OK, "查询成功", admins);
 }


 private TUser getCurrentUser(){
  String username = SecurityUtil.getCurrentUsername();
  return userMapper.getUserByName(username);
 }

}

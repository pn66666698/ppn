package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.vo.UserInfoVO;

import java.util.Map;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/9    
 */
public interface UserService  {
 TUser getUserByName(String username);
 Result<?> register(String username, String password, String role, String phone, String merchantName, String contactPerson);
 Result<?> findAll();
 Result<?> getMySelf();
 Result<?> updateAvatar(String avatar);
 Result<?> updatePwd(Map<String, String> claims);
 Result<?> edit(UserInfoVO userInfoDTO);

 PageResult<TUser> findByPage(Integer pageNum, Integer pageSize, String key, String role, String time, String id);

 Result<?> getDetail(Integer id);

 Result<?> updateStatus(Integer id, Integer status);

 Result<?> delete(Integer id);

 Result<?> resetPwd(Integer id);

    TUser getUserById(Integer userId);

    Result<?> getAllAdmin();
}

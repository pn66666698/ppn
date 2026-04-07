package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.service.UserService;
import com.ppn.bishe.vo.UserInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/9
 */
@RestController
@RequestMapping("/user")
@Api(tags = "用户管理")
public class UserController {

     @Autowired
     private UserService userService;

    /**
     * 用户注册通用方法
     * @param username 用户名
     * @param password 密码
     * @param role 角色类型(user/hotel_merchant)
     * @param phone 联系电话
     * @param merchantName 商户名称(仅商家注册需要)
     * @param contactPerson 联系人(仅商家注册需要)
     * @return 注册结果
     */
     @ApiOperation("用户注册")
     @PostMapping("/register")
     public Result<?> register(@ApiParam (value = "用户名") @RequestParam String username,
                               @ApiParam (value = "密码")@RequestParam String password,
                               @ApiParam (value = "角色")@RequestParam String role ,
                               @ApiParam (value = "联系电话")@RequestParam  String phone,
                               @ApiParam (value = "商家名称")@RequestParam(required = false) String merchantName,
                               @ApiParam(value = "联系人名称") @RequestParam (required = false) String contactPerson){

          return userService.register(username,password,role,phone,merchantName,contactPerson);
     }

    @GetMapping("/findAll")
    @ApiOperation("查询所有用户")
    // 仅允许admin角色访问
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> findAll() {
        return userService.findAll();
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/myself")
    public Result<?> getMySelf(){
      return userService.getMySelf();
    }
    /**
     * 分页条件查询用户
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param key 查询条件
     * @param role 角色
     * @param time 按照时间排序
     * @return 查询结果
     */
    @ApiOperation(value = "分页条件查询用户")
    @GetMapping("/findByPage")
    @PreAuthorize("hasAuthority('admin')")
    public Result<PageResult<TUser>> findByPage(
            @ApiParam(value = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "查询条件") @RequestParam(required = false) String key,
            @ApiParam(value = "角色") @RequestParam(required = false) String role,
            // 注意：time参数没有设置required=false，前端必须传递（即使为空字符串）
            @ApiParam(value = "时间排序(asc/desc)") @RequestParam(required = false) String time,
            @ApiParam(value = "ID排序(asc/desc)") @RequestParam(required = false) String id) {

        // 调用Service获取自定义分页结果，直接返回
        PageResult<TUser> pageResult = userService.findByPage(pageNum, pageSize, key, role, time, id);
        return new Result<>(true, OK, "查询成功", pageResult);
    }
    @ApiOperation("更新用户头像")
    @PutMapping("/updateAvatar")
    public Result<?> updateAvatar(@RequestParam String avatar){
         return userService.updateAvatar(avatar);
    }

    @ApiOperation(value = "修改密码")
    @PutMapping("/updatePwd")
    public Result<?> updatePwd(@ApiParam(value = "用户信息") @RequestBody Map<String,String> claims){
        return userService.updatePwd(claims);
    }
    @PutMapping("/edit")
    @ApiOperation(value = "修改用户信息")
    public Result<?> edit(@ApiParam (value = "用户信息")@RequestBody UserInfoVO userInfoDTO){
        return userService.edit(userInfoDTO);
    }


    @GetMapping("/getDetail/{id}")
    @ApiOperation(value = "获取用户详情")
    public Result<?> getDetail(@PathVariable("id") Integer id){
        return userService.getDetail(id);
    }

    @ApiOperation(value = "修改用户状态")
    @PutMapping("/updateStatus")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> updateStatus(@ApiParam(value = "用户ID") @RequestParam Integer id,
                                  @ApiParam(value = "用户状态") @RequestParam Integer status){
        return userService.updateStatus(id,status);
    }

    @DeleteMapping("/delete")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> delete(@ApiParam(value = "用户ID") @RequestParam Integer id){
        return userService.delete(id);
    }

    @PostMapping("/resetPwd")
    @ApiOperation(value = "管理员重置用户密码")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> resetPwd(@ApiParam(value = "用户ID") @RequestParam Integer id){
        return userService.resetPwd(id);
    }

    @GetMapping("/getAllAdmin")
    @ApiOperation(value = "获取所有管理员")
    //选择客服
    public Result<?> getAllAdmin(){
        return userService.getAllAdmin();
    }
}

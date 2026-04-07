package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.service.HotelOrderService;
import com.ppn.bishe.vo.AddHotelOrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Min;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/11
 */
@RestController
@RequestMapping("/userHotelOrder")
@Api(tags = "用户酒店订单管理")
public class UserHotelOrderController {
   @Autowired
 private HotelOrderService hotelOrderService;


   @GetMapping("/queryToPayPage")
   @ApiOperation("分页查询用户酒店待支付订单")
   @PreAuthorize("hasAuthority('user')")
   public Result<?> queryToPayPage(@RequestParam(defaultValue = "1")@Min(value = 1) Integer pageNum,
                              @RequestParam(defaultValue = "10")@Min(value = 1) Integer pageSize,
                              @RequestParam(required = false) String key){
       return hotelOrderService.queryToPayPage(pageNum, pageSize, key);
   }


    @GetMapping("/queryToGoPage")
    @ApiOperation("分页查询用户酒店待出行订单")
    @PreAuthorize("hasAuthority('user')")
    public Result<?> queryToGoPage(@RequestParam(defaultValue = "1")@Min(value = 1) Integer pageNum,
                               @RequestParam(defaultValue = "10")@Min(value = 1) Integer pageSize,
                               @RequestParam(required = false) String key
    ){
        return hotelOrderService.queryToGoPage(pageNum, pageSize, key);
    }


    @GetMapping("/queryAllPage")
    @ApiOperation("分页查询用户酒店所有订单")
    @PreAuthorize("hasAuthority('user')")
    public Result<?> queryAllPage(@RequestParam(defaultValue = "1")@Min(value = 1) Integer pageNum,
                                   @RequestParam(defaultValue = "10")@Min(value = 1) Integer pageSize,
                                   @RequestParam(required = false) String key
    ){
        return hotelOrderService.queryAllPage(pageNum, pageSize, key);
    }

   @DeleteMapping("/delete/{orderId}")
    @ApiOperation("删除用户酒店订单")
    @PreAuthorize("hasAuthority('user')")
    public Result<?> delete(@PathVariable Integer orderId){
       return hotelOrderService.delete(orderId);
   }

    @PutMapping("/cancel/{orderId}")
    @ApiOperation("取消订单（仅待支付订单可取消）")
    @PreAuthorize("hasAuthority('user')")
    public Result<?> cancelOrder(@PathVariable Integer orderId) {
        return hotelOrderService.cancelOrder(orderId);
    }


    @GetMapping("/detail/{orderId}")
    @ApiOperation("查询订单详情（含酒店图片）")
    @PreAuthorize("hasAuthority('user')") // 仅用户可访问
    public Result<?> getOrderDetail(
            @ApiParam(value = "订单ID", required = true)
            @PathVariable Integer orderId) {
        return hotelOrderService.getOrderDetail(orderId);
    }

    /**
     * 添加酒店订单（用户预订）
     */
    @PostMapping("/add")
    @ApiOperation("创建酒店订单（需登录，仅普通用户可操作）")
    @PreAuthorize("hasAuthority('user')") // 权限控制：仅普通用户（t_user.role=user）可调用
    public Result<?> addHotelOrder(@Valid @RequestBody AddHotelOrderVO orderVO) {
        // @Valid 触发VO中的参数校验（如非空、正数等）
        return hotelOrderService.addHotelOrder(orderVO);
    }


}

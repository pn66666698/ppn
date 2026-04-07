package com.ppn.bishe.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.dto.AdminTravelOrderDetailDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.THotelMerchant;
import com.ppn.bishe.entity.TTravelOrder;
import com.ppn.bishe.entity.TTravelRoute;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.*;
import com.ppn.bishe.security.util.SecurityUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

import static com.ppn.bishe.common.StatusCode.ERROR;
import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/23
 */
@RestController
@RequestMapping("/travelMerchantOrder")
@Api(tags = "商户订单管理")
public class TravelMerchantOrderController {
    @Autowired
    private TravelMerchantOrderMapper travelMerchantOrderMapper;
    @Autowired
    private TUserMapper userMapper;
    @Autowired
    private TTravelOrderMapper orderMapper;
    @Autowired
    private THotelMerchantMapper merchantMapper;
    @Autowired
    private TTravelRouteMapper travelRouteMapper;

    @GetMapping("/queryByPage")
    @PreAuthorize("hasAuthority('route_merchant')")
    @ApiOperation("分页查询商户订单")
    public Result<?> queryByPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                 @RequestParam(required = false) String key) {
        TUser user = getCurrentUser();
        Integer offset = (pageNum - 1) * pageSize;
        Long count = travelMerchantOrderMapper.countByCondition(user.getUserId(), key);
        List<TTravelOrder> list = travelMerchantOrderMapper.queryByPage(user.getUserId(), offset, pageSize, key);
        PageResult pageResult = new PageResult(count, list);
        return new Result<>(true, 200, "查询成功", pageResult);

    }

    @GetMapping("/getDetail/{orderId}")
    @PreAuthorize("hasAuthority('route_merchant')")
    @ApiOperation("查询商户订单详情")
    public Result<?> getDetail(@PathVariable Integer orderId) {
        TUser user = getCurrentUser();

        // 方法1：一次性查询，包含权限验证
        AdminTravelOrderDetailDTO orderDetail = travelMerchantOrderMapper.selectOrderDetailById(
                orderId, user.getUserId());

        if (orderDetail == null) {
            return new Result<>(false, ERROR, "订单不存在或无权限查看", null);
        }
        return new Result<>(true, OK, "查询成功", orderDetail);
    }

    @PutMapping("/updateOrderStatus/{orderId}")
    @ApiOperation("更新订单状态")
    @PreAuthorize("hasAuthority('route_merchant')")
    public Result<?> updateOrderStatus(@PathVariable Integer orderId) {
       TUser user = getCurrentUser();
        THotelMerchant merchant = merchantMapper.selectOne(new QueryWrapper<THotelMerchant>()
                .eq("user_id", getCurrentUser().getUserId()));

        if (merchant == null) {
            return new Result<>(false, StatusCode.ERROR, "商户信息不存在", null);
        }
        // 2. 查询订单信息
        TTravelOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return new Result<>(false, StatusCode.ERROR, "订单不存在", null);
        }
        // 3. 验证订单是否属于当前商户
        TTravelRoute route = travelRouteMapper.selectById(order.getRouteId());
        if (route == null || !route.getSellerId().equals(merchant.getMerchantId())) {
            return new Result<>(false, StatusCode.ERROR, "订单不存在或无权限操作", null);
        }
        // 4. 检查订单状态，只能更新已支付的订单
        if (!"paid".equals(order.getOrderStatus())) {
            return new Result<>(false, StatusCode.ERROR, "只能更新已支付的订单状态", null);
        }
        // 5. 更新订单状态为已完成
        TTravelOrder updateOrder = new TTravelOrder();
        updateOrder.setOrderId(orderId);
        updateOrder.setOrderStatus("completed");
        updateOrder.setUpdateTime(new Date());

        int result = orderMapper.updateById(updateOrder);

        if (result > 0) {
            return new Result<>(true, StatusCode.OK, "订单状态更新成功", null);
        } else {
            return new Result<>(false, StatusCode.ERROR, "订单状态更新失败", null);
        }
    }


    @DeleteMapping("/{orderId}")
    @ApiOperation("删除订单")
    @PreAuthorize("hasAuthority('route_merchant')")
    public Result<?> deleteOrder(@PathVariable Integer orderId) {
        TUser user = getCurrentUser();
        THotelMerchant merchant = merchantMapper.selectOne(new QueryWrapper<THotelMerchant>()
                .eq("user_id", getCurrentUser().getUserId()));

        if (merchant == null) {
            return new Result<>(false, StatusCode.ERROR, "商户信息不存在", null);
        }
        // 2. 查询订单信息
        TTravelOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return new Result<>(false, StatusCode.ERROR, "订单不存在", null);
        }
        // 3. 验证订单是否属于当前商户
        TTravelRoute route = travelRouteMapper.selectById(order.getRouteId());
        if (route.getSellerId() == null || !route.getSellerId().equals(merchant.getMerchantId())) {
            return new Result<>(false, StatusCode.ERROR, "订单不存在或无权限操作", null);
        }
        // 4. 检查订单状态，只能更新已支付的订单
        if (!"completed".equals(order.getOrderStatus()) && !"cancelled".equals(order.getOrderStatus())) {
            return new Result<>(false, StatusCode.ERROR, "只能删除已取消或者已完成的订单", null);
        }
        int result = orderMapper.deleteById(orderId);
        if (result > 0) {
            return new Result<>(true, StatusCode.OK, "订单删除成功", null);
        }
        return new Result<>(false, StatusCode.ERROR, "订单删除失败", null);

    }

    private TUser getCurrentUser() {
        return userMapper.getUserByName(SecurityUtil.getCurrentUsername());
    }
}

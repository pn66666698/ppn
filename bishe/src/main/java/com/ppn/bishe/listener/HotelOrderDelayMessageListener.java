package com.ppn.bishe.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ppn.bishe.constants.MQConstants;
import com.ppn.bishe.entity.THotelOrder;
import com.ppn.bishe.entity.THotelRoom;
import com.ppn.bishe.mapper.THotelOrderMapper;
import com.ppn.bishe.mapper.THotelRoomMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/***
 @auth 潘
 com.ppn.bishe.listenner,
 30925
 2025/11/3
 */
@Component
@Slf4j
public class HotelOrderDelayMessageListener {
 @Autowired
 private THotelOrderMapper orderMapper;

 @Autowired
 private THotelRoomMapper roomMapper;

    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(name = MQConstants.HOTEL_DELAY_QUEUE_NAME),
                    exchange = @Exchange(name = MQConstants.HOTEL_DELAY_EXCHANGE_NAME, delayed = "true"),
                    key = MQConstants.HOTEL_DELAY_ROUTING_KEY
            )
    )
    @Transactional(rollbackFor = Exception.class)
    public void listenHotelOrderDelay(String orderNo) {
     //查询订单
     THotelOrder order = orderMapper.selectOne(new LambdaQueryWrapper<THotelOrder>()
             .eq(THotelOrder::getOrderNo, orderNo));

     if(order == null || !"to_pay".equals(order.getOrderStatus())){
      return;
     }
     //订单不为待支付，设置为取消
     order.setOrderStatus("cancelled");
     order.setUpdateTime(new Date());
     //库存恢复
        Integer roomId = order.getRoomId();
        Integer roomNum = order.getRoomNum();
        THotelRoom room = roomMapper.selectOne(new QueryWrapper<THotelRoom>()
                .eq("room_id", roomId));
        int update = roomMapper.update(null, new LambdaUpdateWrapper<THotelRoom>()
                .setSql("stock = stock + " + roomNum)
                .eq(THotelRoom::getRoomId, roomId));
        log.info("订单库存恢复成功：订单ID：{}，房型ID：{}，恢复数量：{}，恢复后库存：{}",
                order.getOrderId(), roomId, roomNum, room.getStock() + roomNum);

        if(update == 0){
            log.error("取消订单失败：库存恢复失败，订单ID：{}，房型ID：{}，恢复数量：{}", order.getOrderId(), roomId, roomNum);
            return;
        }
        orderMapper.updateById(order);

    }
}

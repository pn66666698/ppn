package com.ppn.bishe.listener;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.constants.MQConstants;
import com.ppn.bishe.entity.TTravelOrder;
import com.ppn.bishe.mapper.TTravelOrderMapper;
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
 com.ppn.bishe.listener,
 30925
 2025/11/3
 */
@Component
@Slf4j
public class TravelOrderDelayMessageListener {

 @Autowired
 private TTravelOrderMapper orderMapper;

 @RabbitListener(
         bindings = @QueueBinding(
                 value = @Queue(name = MQConstants.TRAVEL_DELAY_QUEUE_NAME),
                 exchange = @Exchange(name = MQConstants.TRAVEL_DELAY_EXCHANGE_NAME, delayed = "true"),
                 key = MQConstants.TRAVEL_DELAY_ROUTING_KEY
         )
 )
 @Transactional(rollbackFor = Exception.class)
 public void travelOrderListener(String orderNo){
  TTravelOrder tTravelOrder = orderMapper.selectOne(new QueryWrapper<TTravelOrder>()
          .eq("order_no", orderNo));
  if(tTravelOrder == null || !"to_pay".equals(tTravelOrder.getOrderStatus())){
   return;
  }
  tTravelOrder.setOrderStatus("cancelled");
  tTravelOrder.setUpdateTime(new Date());
  orderMapper.updateById(tTravelOrder);
 }
}

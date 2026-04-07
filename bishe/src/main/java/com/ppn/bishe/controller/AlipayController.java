package com.ppn.bishe.controller;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.config.AlipayConfig;
import com.ppn.bishe.entity.THotelOrder;
import com.ppn.bishe.entity.TPayment;
import com.ppn.bishe.entity.TTravelOrder;
import com.ppn.bishe.mapper.THotelOrderMapper;
import com.ppn.bishe.mapper.TPaymentMapper;
import com.ppn.bishe.mapper.TTravelOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/24
 */
@RestController
@RequestMapping("/alipay")
public class AlipayController {
 @Autowired
 private AlipayConfig alipayConfig;

 @Autowired
 private THotelOrderMapper hotelOrderMapper;
 @Autowired
 private TTravelOrderMapper travelOrderMapper;

 private static final String URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";

 @Autowired
 private TPaymentMapper paymentMapper;
 @GetMapping("/pay")
 public void pay(String orderNo, HttpServletResponse response) throws Exception {
  //订单查询前缀
  if(orderNo.startsWith("HT")){
   //酒店订单
   THotelOrder hotelOrder = hotelOrderMapper.selectOne(new QueryWrapper<THotelOrder>()
           .eq("order_no", orderNo));
   if (hotelOrder == null || !"to_pay".equals(hotelOrder.getOrderStatus())) {
    response.getWriter().write("订单不存在或者订单已完成");
    return;
   }
   if (hotelOrder.getTotalPrice() == null || hotelOrder.getTotalPrice().compareTo(BigDecimal.ZERO) <= 0) {
    response.getWriter().write("订单金额无效");
    return;
   }
   AlipayClient alipayClient = new DefaultAlipayClient(URL, alipayConfig.getAppId(), alipayConfig.getMerchantPrivateKey(), alipayConfig.getFormat(), alipayConfig.getCharset()
           , alipayConfig.getAlipayPublicKey(), alipayConfig.getSignType());
   AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
   request.setNotifyUrl(alipayConfig.getNotifyUrl());
   JSONObject object = new JSONObject();
   object.put("out_trade_no", orderNo);//自己生成的订单编号
   object.put("total_amount", hotelOrder.getTotalPrice());//订单总金额
   object.put("subject", hotelOrder.getRoomType());//订单的收货地址
   object.put("product_code", "FAST_INSTANT_TRADE_PAY");//固定配置
   request.setBizContent(object.toString());
   request.setReturnUrl("http://localhost:5173/home/myOrder");
   String form = "";
   try {
    form = alipayClient.pageExecute(request).getBody();

   } catch (AlipayApiException e) {
    e.printStackTrace();
   }
   response.setContentType("text/html;charset=" + alipayConfig.getCharset());
   response.getWriter().write(form);
   response.getWriter().flush();
   response.getWriter().close();
  }else{
   //旅游订单
   TTravelOrder travelOrder = travelOrderMapper.selectOne(new QueryWrapper<TTravelOrder>()
           .eq("order_no", orderNo));
   if (travelOrder == null || !"to_pay".equals(travelOrder.getOrderStatus())) {
    response.getWriter().write("订单不存在或者订单已完成");
    return;
   }
   if (travelOrder.getTotalPrice() == null || travelOrder.getTotalPrice().compareTo(BigDecimal.ZERO) <= 0) {
    response.getWriter().write("订单金额无效");
    return;
   }
   AlipayClient alipayClient = new DefaultAlipayClient(URL, alipayConfig.getAppId(), alipayConfig.getMerchantPrivateKey(), alipayConfig.getFormat(), alipayConfig.getCharset()
           , alipayConfig.getAlipayPublicKey(), alipayConfig.getSignType());
   AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
   request.setNotifyUrl(alipayConfig.getNotifyUrl());
   JSONObject object = new JSONObject();
   object.put("out_trade_no", orderNo);//自己生成的订单编号
   object.put("total_amount", travelOrder.getTotalPrice());//订单总金额
   object.put("subject", travelOrder.getContactPhone());//订单的收货地址
   object.put("product_code", "FAST_INSTANT_TRADE_PAY");//固定配置
   request.setBizContent(object.toString());
   request.setReturnUrl("http://localhost:5173/home/myOrder");
   String form = "";
   try {
    form = alipayClient.pageExecute(request).getBody();
// 新增：打印form内容，检查是否有乱码
    System.out.println("生成的支付宝表单：" + form);
   } catch (AlipayApiException e) {
    e.printStackTrace();
   }
   response.setCharacterEncoding("UTF-8");
   response.setContentType("text/html;charset=" + alipayConfig.getCharset());
   response.getWriter().write(form);
   response.getWriter().flush();
   response.getWriter().close();
  }

 }


 @PostMapping("/notify")
 public void payNotify(HttpServletRequest request, HttpServletResponse response) throws Exception {
  // 步骤1：获取所有回调参数
  Map<String, String> params = new HashMap<>();
  Map<String, String[]> requestParams = request.getParameterMap();
  for (String name : requestParams.keySet()) {
   params.put(name, request.getParameter(name));
  }

  // 步骤2：先验证签名（必须优先执行）
  String sign = params.get("sign");
  String content = AlipaySignature.getSignCheckContentV1(params);
  boolean checkSignature = AlipaySignature.rsa256CheckContent(content, sign, alipayConfig.getAlipayPublicKey(), alipayConfig.getCharset());

  if (!checkSignature) {
   System.out.println("=======签名验证失败，忽略伪造请求=======");
   response.getWriter().write("fail"); // 告诉支付宝验证失败
   return;
  }

  // 步骤3：验证trade_status非空且为支付成功
  String tradeStatus = params.get("trade_status");
  if (tradeStatus == null || !tradeStatus.equals("TRADE_SUCCESS")) {
   System.out.println("=======非支付成功状态，忽略=======");
   response.getWriter().write("success"); // 非成功状态也返回success避免重试
   return;
  }

  // 步骤4：处理支付成功逻辑（到这里已经是验证通过的合法请求）
  System.out.println("=======支付宝异步回调（支付成功）=======");
  String tradeNo = params.get("out_trade_no");// 商户订单号
  String gmtPayment = params.get("gmt_payment");// 支付时间
  String alipayTrade = params.get("trade_no");// 支付宝交易号

  // 防御：关键参数非空判断
  if (tradeNo == null || gmtPayment == null || alipayTrade == null) {
   System.out.println("=======回调参数不完整，忽略=======");
   response.getWriter().write("fail");
   return;
  }

  try {
   // 处理酒店订单
   if (tradeNo.startsWith("HT")) {
    THotelOrder hotelOrder = hotelOrderMapper.selectOne(new QueryWrapper<THotelOrder>()
            .eq("order_no", tradeNo));
    if (hotelOrder == null) {
     System.out.println("=======酒店订单不存在：" + tradeNo + "=======");
     response.getWriter().write("fail");
     return;
    }
    // 更新订单状态
    hotelOrder.setOrderStatus("paid");
    hotelOrder.setPayTime(new Date());
    hotelOrder.setUpdateTime(new Date());
    hotelOrderMapper.updateById(hotelOrder);

    // 记录支付信息
    TPayment payment = new TPayment();
    payment.setOrderType("hotel");
    payment.setOrderId(hotelOrder.getOrderId());
    payment.setOrderNo(tradeNo);
    payment.setPaymentNo(alipayTrade);
    payment.setTotalAmount(hotelOrder.getTotalPrice());
    payment.setPayType("alipay_sandbox");
    payment.setPayStatus("success");
    payment.setCreateTime(new Date());
    payment.setUpdateTime(new Date());
    // 处理支付时间解析异常
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    try {
     payment.setCallbackTime(sdf.parse(gmtPayment));
    } catch (ParseException e) {
     System.out.println("支付时间解析失败：" + e.getMessage());
     payment.setCallbackTime(new Date()); // 用当前时间兜底
    }
    paymentMapper.insert(payment);

   } else {
    // 处理旅游订单（逻辑同上）
    TTravelOrder travelOrder = travelOrderMapper.selectOne(new QueryWrapper<TTravelOrder>()
            .eq("order_no", tradeNo));
    if (travelOrder == null) {
     System.out.println("=======旅游订单不存在：" + tradeNo + "=======");
     response.getWriter().write("fail");
     return;
    }
    travelOrder.setOrderStatus("paid");
    travelOrder.setPayTime(new Date());
    travelOrder.setUpdateTime(new Date());
    travelOrderMapper.updateById(travelOrder);

    TPayment payment = new TPayment();
    payment.setOrderType("travel");
    payment.setOrderId(travelOrder.getOrderId());
    payment.setOrderNo(tradeNo);
    payment.setPaymentNo(alipayTrade);
    payment.setTotalAmount(travelOrder.getTotalPrice());
    payment.setPayType("alipay_sandbox");
    payment.setPayStatus("success");
    payment.setCreateTime(new Date());
    payment.setUpdateTime(new Date());
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    try {
     payment.setCallbackTime(sdf.parse(gmtPayment));
    } catch (ParseException e) {
     System.out.println("支付时间解析失败：" + e.getMessage());
     payment.setCallbackTime(new Date());
    }
    paymentMapper.insert(payment);
   }

   // 步骤5：处理成功，必须返回"success"告诉支付宝停止重试
   response.getWriter().write("success");
   System.out.println("=======订单状态更新成功=======");

  } catch (Exception e) {
   // 出现异常时返回fail，支付宝会重试
   System.out.println("=======订单状态更新失败：" + e.getMessage() + "=======");
   response.getWriter().write("fail");
  }
 }
}

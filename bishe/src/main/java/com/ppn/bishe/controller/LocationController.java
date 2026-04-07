package com.ppn.bishe.controller;

import com.alibaba.fastjson.JSONObject;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

import static com.ppn.bishe.common.StatusCode.OK;

@RestController
@RequestMapping("/api/location")
public class LocationController {

    @Value("${amap.key}")
    private String amapKey;

    @Value("${amap.url}")
    private String amapUrl;

    private final OkHttpClient client = new OkHttpClient();

    /**
     * 经纬度转具体地址（调用高德地图API）
     */
    @GetMapping("/resolve")
    public Result<String> resolveAddress(
            @RequestParam double latitude, 
            @RequestParam double longitude) {
        try {
            // 构建高德地图API请求URL
            String url = amapUrl + "?location=" + longitude + "," + latitude 
                    + "&key=" + amapKey + "&extensions=base";

            // 发送HTTP请求
            Request request = new Request.Builder().url(url).build();
            Response response = client.newCall(request).execute();
            String responseBody = response.body().string();

            // 解析JSON响应（提取省市区街道）
            JSONObject json = JSONObject.parseObject(responseBody);
            if ("1".equals(json.getString("status"))) {
                JSONObject regeo = json.getJSONObject("regeocode");
                String address = regeo.getString("formatted_address"); // 格式化地址（如：北京市东城区东华门街道天安门）
                return new Result<>(true,OK, "成功",address);
            } else {
                return new Result<>(false, StatusCode.ERROR,"地址解析失败：" + json.getString("info"));
            }
        } catch (IOException e) {
            return new Result<>(false, StatusCode.ERROR,"调用地图API失败");
        }
    }
}
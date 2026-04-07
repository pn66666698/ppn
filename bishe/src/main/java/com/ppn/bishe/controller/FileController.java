package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.ppn.bishe.common.StatusCode.ERROR;
import static com.ppn.bishe.common.StatusCode.OK;

@RestController
@RequestMapping("/files")
@Slf4j
@Api(tags = "文件操作接口")
public class FileController {

 // 从配置文件获取上传根路径（c:/file）
 @Value("${application.upload-path}")
 private String uploadRootPath;

 // 从配置文件获取服务器端口
 @Value("${server.port}")
 private String serverPort;

 /**
  * 文件上传接口（直接上传到c:/file根目录）
  * @param multipartFile 上传的文件
  * @return 上传结果，包含文件访问路径等信息
  */
 @PostMapping("/upload")
 @ApiOperation("文件上传")
 public Result<?> upload(
         @ApiParam(value = "上传的文件", required = true) @RequestParam("file") MultipartFile multipartFile,
         HttpServletRequest request) {
  try {
   // 1. 检查文件是否为空
   if (multipartFile.isEmpty()) {
    return new Result<>(false,ERROR,"上传文件不能为空");
   }

   // 2. 获取文件原始名称和扩展名
   String originalFilename = multipartFile.getOriginalFilename();
   String fileExt = originalFilename.substring(originalFilename.lastIndexOf("."));

   // 3. 生成唯一文件名（UUID + 扩展名）确保不重复
   String fileName = UUID.randomUUID().toString() + fileExt;

   // 4. 确保上传根目录存在
   File rootDir = new File(uploadRootPath);
   if (!rootDir.exists()) {
    boolean mkdirs = rootDir.mkdirs();
    if (!mkdirs) {
     return new Result<>(false, ERROR,"创建上传目录失败：" + uploadRootPath);
    }
   }

   // 5. 保存文件到根目录
   File destFile = new File(uploadRootPath + File.separator + fileName);
   multipartFile.transferTo(destFile);
   log.info("文件上传成功，保存路径：{}", destFile.getAbsolutePath());

   // 6. 构建返回路径（仅文件名，前端会拼接/file）
   String relativePath = fileName;

   // 7. 构建完整访问URL（参考用）
   String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + serverPort;
   String fullUrl = baseUrl + "/file/" + relativePath;

   // 8. 构建返回结果
   Map<String, String> resultMap = new HashMap<>();
   resultMap.put("originalName", originalFilename);
   resultMap.put("fileName", relativePath); // 前端需拼接/file使用
   resultMap.put("fullUrl", fullUrl); // 完整访问URL
   resultMap.put("fileSize", multipartFile.getSize() + "");
   resultMap.put("contentType", multipartFile.getContentType());

   return new Result<>(true, OK,"文件上传成功", resultMap);

  } catch (IOException e) {
   log.error("文件上传失败", e);
   return new Result<>(false, ERROR,"文件上传失败：" + e.getMessage());
  } catch (Exception e) {
   log.error("文件处理异常", e);
   return new Result<>(false, ERROR,"文件处理异常：" + e.getMessage());
  }
 }
}

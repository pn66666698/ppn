import request from "@/utils/request.js";

/**
 * 文件上传接口
 * @param {File} file - 要上传的文件对象（从input[type="file"]中获取）
 * @returns {Promise} - 返回上传结果（包含文件名、访问路径等）
 */
export const fileUploadService = (file) => {
    // 创建FormData对象，用于传递文件（multipart/form-data格式）
    const formData = new FormData();
    // 后端接口要求的参数名为"file"，与后端@RequestParam("file")对应
    formData.append("file", file);
    // 发送POST请求，路径与后端@RequestMapping("/files") + @PostMapping("/upload")对应
    return request.post('/files/upload', formData);
};
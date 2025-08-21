package com.anmory.mofaceswap.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URL;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午6:08
 */

@Slf4j
@Component  // 必须注册为Spring组件才能使用@Value
public class FileUtil {
    // 注意：静态变量不能直接用@Value注入，需要通过setter方法
    private static final String uploadPath = "/usr/local/nginx/files/mo-face-swap/";
    private static final String resultPath = "/usr/local/nginx/files/mo-face-swap/result/";
    private static final String finalUploadPath = "/mo-face-swap/";
    private static final String finalResultPath = "/mo-face-swap/result/";
    public static String uploadFile(MultipartFile file) {
        String path = uploadPath + file.getOriginalFilename();
        log.info("path: " + path);

        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(path)) {
            fos.write(file.getBytes());
            log.info("文件上传成功");
            // /mo-swap-face/1.jpg
            return finalUploadPath + file.getOriginalFilename();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 删除指定路径的文件
     * @param path 文件完整路径
     * @return 是否删除成功
     */
    public static boolean deleteFile(String path) {
        if (path == null || path.trim().isEmpty()) {
            log.error("删除文件失败：路径为空");
            return false;
        }

        File file = new File(path);
        // 检查文件是否存在且是文件（不是目录）
        if (!file.exists()) {
            log.warn("删除文件失败：文件不存在 - " + path);
            return false;
        }
        if (file.isDirectory()) {
            log.error("删除文件失败：路径指向目录而非文件 - " + path);
            return false;
        }

        // 执行删除操作
        boolean isDeleted = file.delete();
        if (isDeleted) {
            log.info("文件删除成功 - " + path);
        } else {
            log.error("文件删除失败（可能没有权限） - " + path);
        }
        return isDeleted;
    }

    /**
     * 根据文件名删除文件（自动拼接上传路径）
     * @param fileName 文件名
     * @return 是否删除成功
     */
    public static boolean deleteFileByName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            log.error("删除文件失败：文件名为空");
            return false;
        }
        // 拼接完整路径
        String fullPath = uploadPath + fileName;
        return deleteFile(fullPath);
    }

    public static String saveMediaResult(String ret, String baseFileName) throws Exception {
        String localResultPath = "";
        if (ret != null && (ret.startsWith("http://") || ret.startsWith("https://"))) {
            String saveDir = resultPath;
            File saveDirFile = new File(saveDir);
            if (!saveDirFile.exists()) {
                saveDirFile.mkdirs();
            }

            String originalFileName = baseFileName.contains(".") ? baseFileName.substring(0, baseFileName.lastIndexOf(".")) : baseFileName;
            String fileExt = getFileExtension(ret); // 仅从文件名部分提取
            if (fileExt == null) {
                fileExt = baseFileName.contains(".") ? baseFileName.substring(baseFileName.lastIndexOf(".")) : ".mp4";
            }
            String saveFileName = originalFileName + "_swap_result_" + System.currentTimeMillis() + fileExt;
            String savePath = saveDir + saveFileName;

            try (InputStream in = new URL(ret).openStream();
                 FileOutputStream fos = new FileOutputStream(savePath)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
                log.info("媒体文件已保存到本地: " + savePath);
                localResultPath = finalResultPath + saveFileName;
            } catch (IOException e) {
                log.error("保存媒体文件失败: " + e.getMessage(), e);
                throw new RuntimeException("媒体文件保存失败", e);
            }
        }
        // /mo-face-swap/result/1.jpg
        return localResultPath;
    }

    // 辅助方法：获取文件扩展名（仅从文件名部分提取）
    private static String getFileExtension(String url) {
        try {
            // 提取基础文件名，忽略查询参数
            String fileName = url.contains("?") ? url.substring(0, url.indexOf("?")) : url;
            fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
            int dotIndex = fileName.lastIndexOf(".");
            if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
                return fileName.substring(dotIndex).toLowerCase();
            }
        } catch (Exception e) {
            log.warn("无法解析URL扩展名: " + url, e);
        }
        return null;
    }
}

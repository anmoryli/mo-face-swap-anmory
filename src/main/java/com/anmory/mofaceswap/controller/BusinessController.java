package com.anmory.mofaceswap.controller;

import com.anmory.mofaceswap.constant.ResultCode;
import com.anmory.mofaceswap.dto.ImgSwapResultDto;
import com.anmory.mofaceswap.dto.Result;
import com.anmory.mofaceswap.service.BusinessService;
import com.anmory.mofaceswap.utils.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午7:23
 */

@Slf4j
@RestController
@RequestMapping("/business")
public class BusinessController {
    private static final String IMG_SERVER = "https://anmory.com";
    @Autowired
    private BusinessService businessService;

    @RequestMapping("/consumeImgSwap")
    public Result<ImgSwapResultDto> consumeImgSwap(
            @RequestParam(value = "srcFile", required = false) MultipartFile srcFile,
            @RequestParam(value = "dstFile", required = false) MultipartFile dstFile,
            @RequestParam(value = "srcUrl", required = false) String srcUrl,
            @RequestParam(value = "dstUrl", required = false) String dstUrl,
            @RequestParam(value = "userId") Integer userId) throws Exception {
        if(userId == null) {
            log.error("用户未登录");
            return Result.fail(ResultCode.USER_NOT_LOGIN);
        }
        log.info("创建图片换脸任务成功");
        ImgSwapResultDto imgSwapResultDto = businessService.consumeFaceSwap(
                srcFile, dstFile, srcUrl, dstUrl, userId);
        if(imgSwapResultDto == null) {
            // 资源耗尽的情况
            return Result.fail(ResultCode.RESOURCE_EXHAUSTED);
        }
        return Result.success(imgSwapResultDto);
    }

    @RequestMapping("/consumeVideoSwap")
    public Result<ImgSwapResultDto> consumeVideoSwap(
            @RequestParam(value = "srcFile", required = false) MultipartFile srcFile,
            @RequestParam(value = "dstFile", required = false) MultipartFile dstFile,
            @RequestParam(value = "srcUrl", required = false) String srcUrl,
            @RequestParam(value = "dstUrl", required = false) String dstUrl,
            @RequestParam(value = "userId") Integer userId) throws Exception {
        if(userId == null) {
            log.error("用户未登录");
            return Result.fail(ResultCode.USER_NOT_LOGIN);
        }
        log.info("创建视频换脸任务成功");
        ImgSwapResultDto imgSwapResultDto = businessService.consumeVideoSwap(
                srcFile, dstFile, srcUrl, dstUrl, userId);
        if(imgSwapResultDto == null) {
            // 资源耗尽的情况
            return Result.fail(ResultCode.RESOURCE_EXHAUSTED);
        }
        return Result.success(imgSwapResultDto);
    }

    @RequestMapping("/consumeAiGenImg")
    public Result<String> consumeAiGenImg(String prompt,
                                          @RequestParam(required = false) String negativePrompt,
                                          @RequestParam(required = false, defaultValue = "1024") String height,
                                          @RequestParam(required = false, defaultValue = "1024") String width,
                                          Integer userId) throws Exception {
        if(userId == null) {
            log.error("用户未登录");
            return Result.fail(ResultCode.USER_NOT_LOGIN);
        }
        log.info("创建AI生成图片任务成功");
        String ret = businessService.consumeAiGenImg(
                prompt, negativePrompt, height, width, userId);
        if(ret == null) {
            // 资源不足的情况
            return Result.fail(ResultCode.RESOURCE_EXHAUSTED);
        }
        return Result.success(ret);
    }

    @RequestMapping("/consumeMultiSwap")
    public Result<String> consumeMultiSwap(Integer userId,
                                           MultipartFile sourceFile,
                                           List<MultipartFile> targetFiles) throws Exception {
        // 先把文件保存到本地
        String sourceImageUrl = IMG_SERVER + FileUtil.uploadFile(sourceFile);
        // 把目标文件批量保存并且生成List的url
        List<String> targetImageUrls = new ArrayList<>();
        for(MultipartFile targetFile : targetFiles) {
            String targetImageUrl = IMG_SERVER + FileUtil.uploadFile(targetFile);
            targetImageUrls.add(targetImageUrl);
        }
        // 获取用户看看是不是没有登录
        if(userId == null) {
            log.error("用户未登录");
            return Result.fail(ResultCode.USER_NOT_LOGIN);
        }
        // 调用接口
        String ret = businessService.performMultiFaceSwapWithValidation(
                userId, sourceImageUrl, targetImageUrls);
        if(ret == null) {
            // 资源不足的情况
            return Result.fail(ResultCode.RESOURCE_EXHAUSTED);
        }
        if(ret.equals("目标图片数量不足")) {
            return Result.fail(ResultCode.RESOURCE_EXHAUSTED, "目标图片数量不足");
        }
        return Result.success(ret);
    }

    // 这里的逻辑和单个是一样的，只是前端进行一个多线程调用,并且拼接在一起
    @RequestMapping("/consumeBatchImgSwap")
    public Result<ImgSwapResultDto> consumeBatchImgSwap(
            @RequestParam(value = "srcFile", required = false) MultipartFile srcFile,
            @RequestParam(value = "dstFile", required = false) MultipartFile dstFile,
            @RequestParam(value = "srcUrl", required = false) String srcUrl,
            @RequestParam(value = "dstUrl", required = false) String dstUrl,
            @RequestParam(value = "userId") Integer userId) throws Exception {
        if(userId == null) {
            log.error("用户未登录");
            return Result.fail(ResultCode.USER_NOT_LOGIN);
        }
        log.info("创建图片换脸任务成功");
        ImgSwapResultDto imgSwapResultDto = businessService.consumeBatchFaceSwap(
                srcFile, dstFile, srcUrl, dstUrl, userId);
        if(imgSwapResultDto == null) {
            // 资源耗尽的情况
            return Result.fail(ResultCode.RESOURCE_EXHAUSTED);
        }
        return Result.success(imgSwapResultDto);
    }
}

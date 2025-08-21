package com.anmory.mofaceswap.service;

import com.anmory.mofaceswap.constant.SwapType;
import com.anmory.mofaceswap.dto.ImgSwapResultDto;
import com.anmory.mofaceswap.mapper.SwapMapper;
import com.anmory.mofaceswap.mapper.UserMapper;
import com.anmory.mofaceswap.model.Swap;
import com.anmory.mofaceswap.model.User;
import com.anmory.mofaceswap.utils.FileUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午5:51
 */

@Slf4j
@Service
public class BusinessService {
    private static final String CREATE_TASK_URL = "https://api.vmodel.ai/api/tasks/v1/create";
    private static final String GET_TASK_URL = "https://api.vmodel.ai/api/tasks/v1/get/";
    private static final String API_TOKEN = System.getenv("SWAP_API_KEY");
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SwapMapper swapMapper;
    @Autowired
    private ImgSwapService imgSwapService;
    @Autowired
    private AiGenImgService aiGenImgService;
    @Autowired
    private MultiFaceSwapService multiFaceSwapService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String IMG_SERVER = "https://anmory.com";

    public User createNewUser() {
        // 创建新用户
        userMapper.createNewUser();
        // 获取新用户的id
        Integer userId = userMapper.getLastUserId();
        return userMapper.selectById(userId);
    }

    /*
    * 后端不负责校验用户是否存在，仅接受请求
    * */
    public ImgSwapResultDto consumeFaceSwap(@RequestParam(value = "srcFile", required = false) MultipartFile srcFile,
                               @RequestParam(value = "dstFile", required = false) MultipartFile dstFile,
                               @RequestParam(value = "srcUrl", required = false) String srcUrl,
                               @RequestParam(value = "dstUrl", required = false) String dstUrl,
                               @RequestParam(value = "userId") Integer userId) throws Exception {
        log.info("srcFile: {}", srcFile);
        log.info("dstFile: {}", dstFile);
        log.info("srcUrl: {}", srcUrl);
        log.info("dstUrl: {}", dstUrl);
        // 1.上传url或者file,判断是url还是file，四种情况，1.url 2.file 3.url+file 4.file+url，都转成url
        // 如果是url就不保存了，是file再暂时保存，保存到服务器，返回url
        // srcUrl和dstUrl作为最后传的url参数
        if((srcFile != null || dstFile != null || (srcUrl != null && dstUrl != null))) {
            if (srcFile != null) {
                // 重新赋值
                srcUrl = IMG_SERVER + FileUtil.uploadFile(srcFile);
            }
            if (dstFile != null) {
                // 重新赋值
                dstUrl = IMG_SERVER + FileUtil.uploadFile(dstFile);
            }
        }
        log.info("srcUrl: " + srcUrl);
        log.info("dstUrl: " + dstUrl);
        // 5.先获取每天的次数，看看次数够不够，再把每天的次数减一
        User user = userMapper.selectById(userId);
        log.info("用户信息：" + user);
        if(user.getDailyFaceSwapLeft() <= 0) {
            // 返回空那么就是次数不足
            return null;
        }
        // 3.调用图片换脸的接口，获取生成的url
        String retUrl = imgSwapService.parseJson(
                imgSwapService.getTaskResult(
                        imgSwapService.sendFaceSwapRequest(dstUrl, srcUrl, SwapType.IMG_SWAP.getFaceSwap())
                )
        );
        log.info("retUrl: " + retUrl);
        // 4.把生成的结果保存到服务器，并存储数据库，删掉原来的文件
        String baseFileName = retUrl.substring(retUrl.lastIndexOf("/") + 1);
        String saveUrl = FileUtil.saveMediaResult(retUrl, baseFileName);
        swapMapper.updateSwapResult(saveUrl, SwapType.IMG_SWAP.getFaceSwap(), userId);
        log.info("saveUrl: " + saveUrl);
        boolean isSrcFileDeleted = false;
        boolean isDstFileDeleted = false;
        if((srcFile != null || dstFile != null || (srcUrl != null && dstUrl != null))) {
            if (srcFile != null) {
                isSrcFileDeleted = FileUtil.deleteFileByName(srcFile.getOriginalFilename());
                log.info("删除文件：" + srcFile.getOriginalFilename());
            }
            if (dstFile != null) {
                isDstFileDeleted = FileUtil.deleteFileByName(dstFile.getOriginalFilename());
                log.info("删除文件：" + dstFile.getOriginalFilename());
            }
        }
        // 6.返回结果
        ImgSwapResultDto imgSwapResultDto = new ImgSwapResultDto();
        imgSwapResultDto.setSrcUrl(srcUrl);
        imgSwapResultDto.setDstUrl(dstUrl);
        if (srcFile != null) {
            imgSwapResultDto.setSrcFileName(srcFile.getOriginalFilename());
        }
        if (dstFile != null) {
            imgSwapResultDto.setDstFileName(dstFile.getOriginalFilename());
        }
        int updateDailyFaceSwapLeft = userMapper.updateDailyFaceSwapLeft(userId);
        imgSwapResultDto.setSwapRetUrl(saveUrl);
        imgSwapResultDto.setDstFileDeleted(isDstFileDeleted);
        imgSwapResultDto.setSrcFileDeleted(isSrcFileDeleted);
        imgSwapResultDto.setUpdateDailyFaceSwapLeft(updateDailyFaceSwapLeft);
        log.info("consumeVideoSwap saveUrl: " + saveUrl);
        log.info("imgSwapResultDto: " + imgSwapResultDto);
        return imgSwapResultDto;
    }

    public ImgSwapResultDto consumeVideoSwap(@RequestParam(value = "srcFile", required = false) MultipartFile srcFile,
                                             @RequestParam(value = "dstFile", required = false) MultipartFile dstFile,
                                             @RequestParam(value = "srcUrl", required = false) String srcUrl,
                                             @RequestParam(value = "dstUrl", required = false) String dstUrl,
                                             @RequestParam(value = "userId") Integer userId) throws Exception {
        // 1.上传url或者file,判断是url还是file，四种情况，1.url 2.file 3.url+file 4.file+url，都转成url
        // 如果是url就不保存了，是file再暂时保存，保存到服务器，返回url
        // srcUrl和dstUrl作为最后传的url参数
        if((srcFile != null || dstFile != null || (srcUrl != null && dstUrl != null))) {
            if (srcFile != null) {
                // 重新赋值
                srcUrl = IMG_SERVER + FileUtil.uploadFile(srcFile);
            }
            if (dstFile != null) {
                // 重新赋值
                dstUrl = IMG_SERVER + FileUtil.uploadFile(dstFile);
            }
        }
        log.info("srcUrl: " + srcUrl);
        log.info("dstUrl: " + dstUrl);
        // 5.先获取每天的次数，看看次数够不够，再把每天的次数减一
        User user = userMapper.selectById(userId);
        log.info("用户信息：" + user);
        if(user.getDailyVideoSwapLeft() <= 0) {
            // 返回空那么就是次数不足
            return null;
        }
        // 3.调用视频换脸的接口，获取生成的url,这里视频换脸的接口和图片换脸是一样的
        String retUrl = imgSwapService.parseJson(
                imgSwapService.getTaskResult(
                        imgSwapService.sendFaceSwapRequest(dstUrl, srcUrl, SwapType.VIDEO_SWAP.getFaceSwap())
                )
        );
        log.info("retUrl: " + retUrl);
        // 4.把生成的结果保存到服务器，并存储数据库，删掉原来的文件
        String baseFileName = retUrl.substring(retUrl.lastIndexOf("/") + 1);
        String saveUrl = FileUtil.saveMediaResult(retUrl, baseFileName);
        swapMapper.updateSwapResult(saveUrl, SwapType.VIDEO_SWAP.getFaceSwap(), userId);
        boolean isSrcFileDeleted = false;
        boolean isDstFileDeleted = false;
        if((srcFile != null || dstFile != null || (srcUrl != null && dstUrl != null))) {
            if (srcFile != null) {
                isSrcFileDeleted = FileUtil.deleteFileByName(srcFile.getOriginalFilename());
                log.info("删除源文件结果：" + isSrcFileDeleted);
            }
            if (dstFile != null) {
                isDstFileDeleted = FileUtil.deleteFileByName(dstFile.getOriginalFilename());
                log.info("删除目标文件结果：" + isDstFileDeleted);
            }
        }
        // 6.返回结果
        ImgSwapResultDto imgSwapResultDto = new ImgSwapResultDto();
        imgSwapResultDto.setSrcUrl(srcUrl);
        imgSwapResultDto.setDstUrl(dstUrl);
        if (srcFile != null) {
            imgSwapResultDto.setSrcFileName(srcFile.getOriginalFilename());
        }
        if (dstFile != null) {
            imgSwapResultDto.setDstFileName(dstFile.getOriginalFilename());
        }
        int updateDailyVideoSwapLeft = userMapper.updateDailyVideoSwapLeft(userId);
        imgSwapResultDto.setSwapRetUrl(saveUrl);
        imgSwapResultDto.setDstFileDeleted(isDstFileDeleted);
        imgSwapResultDto.setSrcFileDeleted(isSrcFileDeleted);
        imgSwapResultDto.setUpdateDailyFaceSwapLeft(updateDailyVideoSwapLeft);
        log.info("consumeVideoSwap saveUrl: " + saveUrl);
        log.info("imgSwapResultDto: " + imgSwapResultDto);
        return imgSwapResultDto;
    }

    public String consumeAiGenImg(String prompt,
                               @RequestParam(required = false) String negativePrompt,
                               @RequestParam(required = false, defaultValue = "1024") String height,
                               @RequestParam(required = false, defaultValue = "1024") String width,
                               Integer userId) throws Exception {
        if(negativePrompt == null)  {
            negativePrompt = "";
        }
        // 5.先获取每天的次数，看看次数够不够，再把每天的次数减一
        User user = userMapper.selectById(userId);
        log.info("用户信息：" + user);
        if(user.getDailyGenImgLeft() <= 0) {
            // 返回空那么就是次数不足
            return null;
        }
        JsonNode taskResult = aiGenImgService.getTaskResult(prompt, negativePrompt, height, width);
        String retUrl = aiGenImgService.parseJson(taskResult);
        userMapper.updateDailyGenImgLeft(userId);
        // 把url保存到本地
        String baseFileName = retUrl.substring(retUrl.lastIndexOf("/") + 1);
        String saveUrl = FileUtil.saveMediaResult(retUrl, baseFileName);
        swapMapper.updateSwapResult(saveUrl, SwapType.GEN_IMG.getFaceSwap(), userId);
        return saveUrl;
    }

    /**
     * 执行多脸替换任务，校验目标图片URL数量
     * @param userId 用户ID
     * @param sourceImageUrl 源图片URL
     * @param targetImageUrls 目标人脸图片URL列表
     * @return 替换结果中的output id
     * @throws Exception 当人脸数量不足或API调用失败时抛出
     */
    public String performMultiFaceSwapWithValidation(int userId,
                                                     String sourceImageUrl,
                                                     List<String> targetImageUrls) throws Exception {
        log.info("开始多脸替换任务，用户ID: {}, 源图片: {}, 目标URL数量: {}", userId, sourceImageUrl, targetImageUrls.size());

        // 5.先获取每天的次数，看看次数够不够，再把每天的次数减一
        User user = userMapper.selectById(userId);
        log.info("用户信息：" + user);
        if(user.getDailyMultiSwapLeft() <= 0) {
            // 返回空那么就是次数不足
            return null;
        }
        // 1. 检测人脸数量
        int detectedFaceCount = multiFaceSwapService.detectFaceCount(sourceImageUrl);
        log.info("检测到的人脸数量: {}", detectedFaceCount);

        // 2. 校验目标URL数量
        if (targetImageUrls.size() < detectedFaceCount) {
            return "目标图片数量不足";
        }

        // 3. 如果目标URL多于人脸数量，截取前detectedFaceCount个
        List<String> selectedTargetUrls = targetImageUrls.stream()
                .limit(detectedFaceCount)
                .collect(Collectors.toList());
        log.info("选择的目标URL: {}", selectedTargetUrls);

        // 4. 创建人脸检测任务以获取detectId
        Map<String, Object> detectRequestBody = new HashMap<>();
        detectRequestBody.put("version", "e99eaddeb86a1db20d6b4a5b4d90c95a8e25b2f5273a1b8117eba69e636cd401");
        Map<String, Object> detectInput = new HashMap<>();
        detectInput.put("source", sourceImageUrl);
        detectRequestBody.put("input", detectInput);

        String detectJsonBody = objectMapper.writeValueAsString(detectRequestBody);
        HttpRequest detectRequest = HttpRequest.newBuilder()
                .uri(URI.create(CREATE_TASK_URL))
                .header("Authorization", "Bearer " + API_TOKEN)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(detectJsonBody))
                .build();

        HttpResponse<String> detectResponse = httpClient.send(
                detectRequest,
                HttpResponse.BodyHandlers.ofString()
        );
        JsonNode detectResult = objectMapper.readTree(detectResponse.body());
        log.info("人脸检测响应Service: {}", detectResult);
        // 根据task_id获取人脸检测结果
        String taskIdDetect = multiFaceSwapService.parseTaskId(detectResult);
        JsonNode toGetDetectId = multiFaceSwapService.pollTaskResult(taskIdDetect);
        String detectId = multiFaceSwapService.parseDetectId(toGetDetectId);
        log.info("detectId: {}", detectId);

        // 5. 创建多脸替换任务
        JsonNode createResponse = multiFaceSwapService.createMultiFaceSwapTask(detectId, selectedTargetUrls);
        String taskId = multiFaceSwapService.parseTaskId(createResponse);
        log.info("taskId: {}", taskId);
        if (taskId == null) {
            throw new RuntimeException("未能获取多脸替换任务ID");
        }

        // 6. 轮询任务结果
        JsonNode taskResult = multiFaceSwapService.pollTaskResult(taskId);
        log.info("taskResult: {}", taskResult);

        // 7. 解析结果ID
        String outputId = multiFaceSwapService.parseOutputId(taskResult);
        log.info("outputId: {}", outputId);
        // 把结果保存到本地服务器再返回给用户
        String baseName = outputId.substring(outputId.lastIndexOf("/") + 1);
        String outputImageUrl = FileUtil.saveMediaResult(outputId,baseName);

        // 8. 记录到swap表
        Swap swap = new Swap();
        swap.setUserId(userId);
        swap.setSwapPath(outputId);
        swap.setType("multiSwap");
        swapMapper.updateSwapResult(outputImageUrl, SwapType.MULTI_SWAP.getFaceSwap(), userId);
        log.info("已记录多脸替换任务到swap表，swapId: {}", swap.getSwapId());
        userMapper.updateDailyMultiSwapLeft(userId);
        return IMG_SERVER + outputImageUrl;
    }

    public ImgSwapResultDto consumeBatchFaceSwap(@RequestParam(value = "srcFile", required = false) MultipartFile srcFile,
                                            @RequestParam(value = "dstFile", required = false) MultipartFile dstFile,
                                            @RequestParam(value = "srcUrl", required = false) String srcUrl,
                                            @RequestParam(value = "dstUrl", required = false) String dstUrl,
                                            @RequestParam(value = "userId") Integer userId) throws Exception {
        // 1.上传url或者file,判断是url还是file，四种情况，1.url 2.file 3.url+file 4.file+url，都转成url
        // 如果是url就不保存了，是file再暂时保存，保存到服务器，返回url
        // srcUrl和dstUrl作为最后传的url参数
        if((srcFile != null || dstFile != null || (srcUrl != null && dstUrl != null))) {
            if (srcFile != null) {
                // 重新赋值
                srcUrl = IMG_SERVER + FileUtil.uploadFile(srcFile);
            }
            if (dstFile != null) {
                // 重新赋值
                dstUrl = IMG_SERVER + FileUtil.uploadFile(dstFile);
            }
        }
        log.info("srcUrl: " + srcUrl);
        log.info("dstUrl: " + dstUrl);
        // 5.先获取每天的次数，看看次数够不够，再把每天的次数减一
        User user = userMapper.selectById(userId);
        log.info("用户信息：" + user);
        if(user.getDailyBatchSwapLeft() <= 0) {
            // 返回空那么就是次数不足
            return null;
        }
        // 3.调用图片换脸的接口，获取生成的url
        String retUrl = imgSwapService.parseJson(
                imgSwapService.getTaskResult(
                        imgSwapService.sendFaceSwapRequest(dstUrl, srcUrl, SwapType.BATCH_SWAP.getFaceSwap())
                )
        );
        log.info("retUrl: " + retUrl);
        // 4.把生成的结果保存到服务器，并存储数据库，删掉原来的文件
        String baseFileName = retUrl.substring(retUrl.lastIndexOf("/") + 1);
        String saveUrl = FileUtil.saveMediaResult(retUrl, baseFileName);
        swapMapper.updateSwapResult(saveUrl, SwapType.IMG_SWAP.getFaceSwap(), userId);
        boolean isSrcFileDeleted = false;
        boolean isDstFileDeleted = false;
        if((srcFile != null || dstFile != null || (srcUrl != null && dstUrl != null))) {
            if (srcFile != null) {
                isSrcFileDeleted = FileUtil.deleteFileByName(srcFile.getOriginalFilename());
                log.info("删除文件：" + srcFile.getOriginalFilename());
            }
            if (dstFile != null) {
                isDstFileDeleted = FileUtil.deleteFileByName(dstFile.getOriginalFilename());
                log.info("删除文件：" + dstFile.getOriginalFilename());
            }
        }
        // 6.返回结果
        ImgSwapResultDto imgSwapResultDto = new ImgSwapResultDto();
        imgSwapResultDto.setSrcUrl(srcUrl);
        imgSwapResultDto.setDstUrl(dstUrl);
        if (srcFile != null) {
            imgSwapResultDto.setSrcFileName(srcFile.getOriginalFilename());
        }
        if (dstFile != null) {
            imgSwapResultDto.setDstFileName(dstFile.getOriginalFilename());
        }
        int getDailyBatchSwapLeft = userMapper.updateDailyBatchSwapLeft(userId);
        imgSwapResultDto.setSwapRetUrl(saveUrl);
        imgSwapResultDto.setDstFileDeleted(isDstFileDeleted);
        imgSwapResultDto.setSrcFileDeleted(isSrcFileDeleted);
        imgSwapResultDto.setUpdateDailyFaceSwapLeft(getDailyBatchSwapLeft);
        log.info("consumeVideoSwap saveUrl: " + saveUrl);
        log.info("imgSwapResultDto: " + imgSwapResultDto);
        return imgSwapResultDto;
    }
}

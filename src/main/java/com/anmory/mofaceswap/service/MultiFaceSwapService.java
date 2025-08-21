package com.anmory.mofaceswap.service;

import com.anmory.mofaceswap.mapper.SwapMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * @author Anmory
 * @description Service for multi-face swap operations
 * @date 2025-08-20
 */
@Slf4j
@Service
public class MultiFaceSwapService {
    private static final String CREATE_TASK_URL = "https://api.vmodel.ai/api/tasks/v1/create";
    private static final String GET_TASK_URL = "https://api.vmodel.ai/api/tasks/v1/get/";
    private static final String API_TOKEN = System.getenv("SWAP_API_KEY");
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 检测图片中的人脸数量
     * @param sourceImageUrl 源图片URL
     * @return 人脸数量
     * @throws Exception 如果检测失败
     */
    public int detectFaceCount(String sourceImageUrl) throws Exception {
        // 构建人脸检测任务请求
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("version", "e99eaddeb86a1db20d6b4a5b4d90c95a8e25b2f5273a1b8117eba69e636cd401");

        Map<String, Object> input = new HashMap<>();
        input.put("source", sourceImageUrl);
        requestBody.put("input", input);

        // 转换为JSON
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        log.info("人脸检测请求体: {}", jsonBody);

        // 发送请求
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(CREATE_TASK_URL))
                .header("Authorization", "Bearer " + API_TOKEN)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        JsonNode createResponse = objectMapper.readTree(response.body());
        log.info("人脸检测响应: {}", createResponse);

        String taskId = parseTaskId(createResponse);
        if (taskId == null) {
            throw new RuntimeException("未能获取人脸检测任务ID");
        }

        // 轮询任务结果
        JsonNode taskResult = pollTaskResult(taskId);
        return getDetectedFaceCount(taskResult);
    }

    public String parseDetectId(JsonNode taskResult) {
        if (taskResult == null) {
            return null;
        }

        // 检查 code 是否为 200
        if (!taskResult.has("code") || taskResult.get("code").asInt() != 200) {
            throw new IllegalArgumentException("任务结果无效或状态码不为200");
        }

        // 获取 result 节点
        if (taskResult.has("result")) {
            taskResult = taskResult.get("result");
        } else {
            throw new IllegalArgumentException("缺少 result 字段");
        }

        // 检查 output 数组
        if (taskResult.has("output") && taskResult.get("output").isArray()) {
            JsonNode outputArray = taskResult.get("output");
            if (outputArray.size() > 0) {
                JsonNode firstOutput = outputArray.get(0);
                if (firstOutput.has("id")) {
                    return firstOutput.get("id").asText();
                }
            }
        }

        throw new IllegalArgumentException("无法解析 output 中的 id");
    }

    public int getDetectedFaceCount(JsonNode detectResult) {
        if (detectResult == null) {
            throw new IllegalArgumentException("人脸检测结果不能为空");
        }

        JsonNode resultNode = detectResult.has("result") ? detectResult.get("result") : detectResult;

        if (resultNode.has("output") && resultNode.get("output").isArray()) {
            JsonNode outputArray = resultNode.get("output");
            for (JsonNode outputElement : outputArray) {
                if (outputElement.has("faces") && outputElement.get("faces").isArray()) {
                    return outputElement.get("faces").size();
                }
            }
        }

        throw new IllegalArgumentException("无法从检测结果中获取人脸数量");
    }

    public JsonNode createMultiFaceSwapTask(String detectId, List<String> targetImageUrls) throws Exception {
        ArrayNode faceMapArray = objectMapper.createArrayNode();

        for (int i = 0; i < targetImageUrls.size(); i++) {
            String rawUrl = targetImageUrls.get(i).trim();
            String pureUrl;

            try {
                JsonNode urlNode = objectMapper.readTree(rawUrl);
                pureUrl = urlNode.has("target") ? urlNode.get("target").asText().trim() : rawUrl;
            } catch (Exception e) {
                pureUrl = rawUrl;
            }

            pureUrl = pureUrl.replaceAll("[\"']", "").trim();

            if (!pureUrl.matches("^(https?|ftp)://.*$")) {
                throw new IllegalArgumentException("无效的URL格式: " + pureUrl);
            }

            ObjectNode faceNode = objectMapper.createObjectNode();
            faceNode.put("face_id", i);
            faceNode.put("target", pureUrl);
            faceMapArray.add(faceNode);
        }

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("version", "3eb35274fb2bbdbef1edb1f6200a79775eac3e39fb03d30dcecd6d4e9ed38c0a");

        Map<String, Object> input = new HashMap<>();
        input.put("detect_id", detectId);
        input.put("face_map", faceMapArray.toString());
        input.put("disable_safety_checker", true);
        requestBody.put("input", input);

        String jsonBody = objectMapper.writeValueAsString(requestBody);
        log.info("多脸替换请求体: {}", jsonBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(CREATE_TASK_URL))
                .header("Authorization", "Bearer " + API_TOKEN)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        log.info("response: {}", response.body());

        return objectMapper.readTree(response.body());
    }

    public String parseTaskId(JsonNode createResponse) {
        if (createResponse == null) {
            log.info("createResponse为null，无法解析task_id");
            return null;
        }

        if (createResponse.has("result") && createResponse.get("result").isObject()) {
            JsonNode resultNode = createResponse.get("result");
            if (resultNode.has("task_id")) {
                String taskId = resultNode.get("task_id").asText();
                log.info("从result节点解析到task_id: {}", taskId);
                return taskId;
            } else {
                log.info("result节点中不包含task_id字段");
                return null;
            }
        }

        if (createResponse.has("task_id")) {
            String taskId = createResponse.get("task_id").asText();
            log.info("从根节点解析到task_id: {}", taskId);
            return taskId;
        }

        log.info("响应中未找到task_id字段");
        return null;
    }

    public JsonNode pollTaskResult(String taskId) throws Exception {
        int maxRetries = 60;
        int retryInterval = 3000;
        int retryCount = 0;

        while (retryCount < maxRetries) {
            log.info("正在查询任务结果... 第{}次", retryCount + 1);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GET_TASK_URL + taskId))
                    .header("Authorization", "Bearer " + API_TOKEN)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            JsonNode taskResponse = objectMapper.readTree(response.body());
            log.info("taskResponse: {}", taskResponse);

            JsonNode resultNode = taskResponse.has("result") && taskResponse.get("result").isObject()
                    ? taskResponse.get("result")
                    : taskResponse;

            if (resultNode.has("status")) {
                String status = resultNode.get("status").asText();
                log.info("status: {}", status);

                if ("succeeded".equals(status)) {
                    return taskResponse;
                } else if ("failed".equals(status)) {
                    String error = resultNode.has("error") ? resultNode.get("error").asText() : "未知错误";
                    throw new RuntimeException("多脸替换任务失败: " + error);
                }
            } else {
                log.info("响应中未找到status字段，继续等待...");
            }

            retryCount++;
            if (retryCount < maxRetries) {
                Thread.sleep(retryInterval);
            }
        }

        throw new TimeoutException("多脸替换任务超时，超过最大重试次数");
    }

    public String parseOutputId(JsonNode taskResult) {
        if (taskResult == null) {
            return null;
        }

        JsonNode resultNode = taskResult.has("result") && taskResult.get("result").isObject()
                ? taskResult.get("result")
                : taskResult;

        if (resultNode.has("output") && resultNode.get("output").isArray()) {
            JsonNode outputArray = resultNode.get("output");
            if (outputArray.size() > 0) {
                JsonNode firstOutput = outputArray.get(0);
                log.info("firstOutput: {}", firstOutput);
                return firstOutput.asText();
            }
        }

        throw new IllegalArgumentException("无法解析多脸替换结果中的output id");
    }
}
package com.anmory.mofaceswap.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午7:44
 */

@Slf4j
@Service
public class AiGenImgService {
    private final HttpClient httpClient;
    private final String API_KEY = System.getenv("DASHSCOPE_API_KEY");
    private static final int POLLING_INTERVAL_COUNT = 5; // 轮询间隔次数
    private static final int MAX_POLLING_ATTEMPTS = 60; // 最大轮询次数
    private static final int MAX_RETRIES = 3; // 最大重试次数
    private static final long INITIAL_BACKOFF_MS = 1000; // 初始退避时间 (毫秒)
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10); // 连接超时

    public AiGenImgService() {
        if (API_KEY == null || API_KEY.isEmpty()) {
            throw new IllegalStateException("DASHSCOPE_API_KEY environment variable is not set");
        }
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
    }

    private HttpResponse<String> sendWithRetry(HttpRequest request) throws Exception {
        for (int retry = 0; retry < MAX_RETRIES; retry++) {
            try {
                return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            } catch (IOException | InterruptedException e) {
                if (retry == MAX_RETRIES - 1) {
                    System.out.println("请求失败，经过最大重试次数: " + e.getMessage());
                    throw e;
                }
                long backoff = INITIAL_BACKOFF_MS * (long) Math.pow(2, retry);
                System.out.println("请求失败，重试 " + (retry + 1) + " 次，退避 " + backoff + " ms: " + e.getMessage());
                Thread.sleep(backoff);
            }
        }
        throw new Exception("Unexpected error in sendWithRetry");
    }

    public String createImageTask(String prompt, String negativePrompt,
                                  String height,
                                  String width) throws Exception {
        if (prompt == null || prompt.isEmpty()) {
            throw new IllegalArgumentException("Prompt cannot be null or empty");
        }

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode requestBody = mapper.createObjectNode();

        requestBody.put("model", "wan2.2-t2i-flash");

        ObjectNode inputNode = mapper.createObjectNode();
        inputNode.put("prompt", prompt);
        inputNode.put("negative_prompt", negativePrompt);
        requestBody.set("input", inputNode);

        ObjectNode parametersNode = mapper.createObjectNode();
        parametersNode.put("size", height + "*" + width);
        parametersNode.put("n", 1);
        parametersNode.put("prompt_extend", false); // 修正原代码中的空格错误
        requestBody.set("parameters", parametersNode);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://dashscope.aliyuncs.com/api/v1/services/aigc/text2image/image-synthesis"))
                .header("X-DashScope-Async", "enable")
                .header("Authorization", "Bearer " + API_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(requestBody)))
                .build();

        HttpResponse<String> response = sendWithRetry(request);
        System.out.println("创建任务响应: " + response.body());

        if (response.statusCode() != 200) {
            throw new Exception("API 返回非200状态码: " + response.statusCode() + ", 响应: " + response.body());
        }

        JsonNode jsonResponse;
        try {
            jsonResponse = mapper.readTree(response.body());
        } catch (Exception e) {
            throw new Exception("JSON 解析失败: " + e.getMessage());
        }

        String taskId = jsonResponse.path("output").path("task_id").asText();
        if (taskId == null || taskId.isEmpty()) {
            throw new Exception("无法从响应中提取 task_id");
        }
        return taskId;
    }

    public JsonNode getTaskResult(String prompt, String negativePrompt,
                                  String height,
                                  String width) throws Exception {
        String taskId = createImageTask(prompt, negativePrompt, height, width);
        System.out.println("已创建任务ID: " + taskId);

        int attempts = 0;
        while (attempts < MAX_POLLING_ATTEMPTS) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://dashscope.aliyuncs.com/api/v1/tasks/" + taskId))
                    .header("Authorization", "Bearer " + API_KEY)
                    .GET()
                    .build();

            HttpResponse<String> response;
            try {
                response = sendWithRetry(request);
            } catch (Exception e) {
                System.out.println("轮询请求失败: " + e.getMessage());
                attempts++;
                Thread.sleep(5000); // 即使重试失败，也继续轮询
                continue;
            }

            System.out.println("轮询任务状态 (第 " + (attempts + 1) + " 次尝试): " + response.body());

            if (response.statusCode() != 200) {
                System.out.println("轮询返回非200状态码: " + response.statusCode());
                attempts++;
                Thread.sleep(5000);
                continue;
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonResponse;
            try {
                jsonResponse = mapper.readTree(response.body());
            } catch (Exception e) {
                System.out.println("轮询 JSON 解析失败: " + e.getMessage());
                attempts++;
                Thread.sleep(5000);
                continue;
            }

            String taskStatus = jsonResponse.path("output").path("task_status").asText();
            if ("SUCCEEDED".equals(taskStatus)) {
                System.out.println("任务成功完成: " + taskId);
                return jsonResponse;
            } else if ("FAILED".equals(taskStatus) || "CANCELED".equals(taskStatus) || "UNKNOWN".equals(taskStatus)) {
                System.out.println("任务失败或取消: " + taskId);
                throw new Exception("任务执行失败，状态: " + taskStatus);
            }

            attempts++;
            if (attempts % POLLING_INTERVAL_COUNT == 0) {
                System.out.println("轮询间隔，当前尝试次数: " + attempts);
            }
            Thread.sleep(5000);
        }

        System.out.println("任务轮询超时: " + taskId);
        throw new Exception("任务轮询超过最大尝试次数");
    }

    public String parseJson(JsonNode jsonNode) {
        if (jsonNode == null) {
            return null;
        }
        if (jsonNode.has("output")) {
            JsonNode outputNode = jsonNode.get("output");
            if (outputNode.has("results")) {
                JsonNode resultsArray = outputNode.get("results");
                if (resultsArray.isArray() && resultsArray.size() > 0) {
                    JsonNode firstResult = resultsArray.get(0);
                    if (firstResult.has("url")) {
                        return firstResult.get("url").asText();
                    }
                }
            }
        }
        return null;
    }
}

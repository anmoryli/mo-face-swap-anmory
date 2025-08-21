package com.anmory.mofaceswap.controller;

import com.anmory.mofaceswap.mapper.AdminMapper;
import com.anmory.mofaceswap.mapper.SwapMapper;
import com.anmory.mofaceswap.mapper.UserMapper;
import com.anmory.mofaceswap.mapper.VisitsMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * @author Anmory
 * @description REST Controller for admin operations
 * @date 2025-08-20
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminMapper adminMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private VisitsMapper visitsMapper;
    @Autowired
    private SwapMapper swapMapper;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Autowired
    public AdminController(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    // 用户行为监控 - 查询接口请求频率
    @GetMapping("/requests/frequency")
    public ResponseEntity<ApiResponse> getRequestFrequencyManual(
            @RequestParam String startTime,
            @RequestParam String endTime) {

        log.info("Query request frequency (manual parse): start={}, end={}", startTime, endTime);

        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);

            if (start.isAfter(end)) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "开始时间不能晚于结束时间"));
            }

            var result = adminMapper.getRequestFrequency(start, end);
            return ResponseEntity.ok(new ApiResponse("success", result));

        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 用户行为监控 - 查询用户操作轨迹
    @GetMapping("/users/{userId}/trace")
    public ResponseEntity<ApiResponse> getUserSwapTrace(
            @PathVariable int userId,
            @RequestParam String startTime,
            @RequestParam String endTime) {
        log.info("Query user trace: userId={}, start={}, end={}", userId, startTime, endTime);
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            if (start.isAfter(end)) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "开始时间不能晚于结束时间"));
            }
            var result = adminMapper.getUserSwapTrace(userId, start, end);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query user trace failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 次数限制管理 - 全局修改次数
    @PutMapping("/limits/global")
    public ResponseEntity<ApiResponse> updateGlobalLimits(
            @RequestParam int faceSwap,
            @RequestParam int videoSwap,
            @RequestParam int multiSwap,
            @RequestParam int batchSwap,
            @RequestParam int genImg) {
        log.info("Update global limits: faceSwap={}, videoSwap={}, multiSwap={}, batchSwap={}, genImg={}",
                faceSwap, videoSwap, multiSwap, batchSwap, genImg);
        try {
            int rows = adminMapper.updateGlobalLimits(faceSwap, videoSwap, multiSwap, batchSwap, genImg);
            return ResponseEntity.ok(new ApiResponse("Updated " + rows + " users", null));
        } catch (Exception e) {
            log.error("Update global limits failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "更新失败"));
        }
    }

    // 次数限制管理 - 修改单个用户次数
    @PutMapping("/users/{userId}/limits")
    public ResponseEntity<ApiResponse> updateUserLimits(
            @PathVariable int userId,
            @RequestParam int faceSwap,
            @RequestParam int videoSwap,
            @RequestParam int multiSwap,
            @RequestParam int batchSwap,
            @RequestParam int genImg) {
        log.info("Update user limits: userId={}, faceSwap={}, videoSwap={}, multiSwap={}, batchSwap={}, genImg={}",
                userId, faceSwap, videoSwap, multiSwap, batchSwap, genImg);
        try {
            int rows = adminMapper.updateUserLimits(userId, faceSwap, videoSwap, multiSwap, batchSwap, genImg);
            return rows > 0 ? ResponseEntity.ok(new ApiResponse("success", null))
                    : ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("User not found", null));
        } catch (Exception e) {
            log.error("Update user limits failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "更新失败"));
        }
    }

    // 次数限制管理 - 重置用户次数
    @PostMapping("/users/{userId}/limits/reset")
    public ResponseEntity<ApiResponse> resetUserLimits(@PathVariable int userId) {
        log.info("Reset user limits: userId={}", userId);
        try {
            int rows = adminMapper.resetUserLimits(userId);
            return rows > 0 ? ResponseEntity.ok(new ApiResponse("success", null))
                    : ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("User not found", null));
        } catch (Exception e) {
            log.error("Reset user limits failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "重置失败"));
        }
    }

    // 设备/IP封禁 - 禁用用户
    @PostMapping("/users/{userId}/disable")
    public ResponseEntity<ApiResponse> disableUser(@PathVariable int userId) {
        log.info("Disable user: userId={}", userId);
        try {
            int rows = adminMapper.disableUser(userId);
            return rows > 0 ? ResponseEntity.ok(new ApiResponse("success", null))
                    : ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("User not found", null));
        } catch (Exception e) {
            log.error("Disable user failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "禁用失败"));
        }
    }

    // 设备/IP封禁 - 启用用户
    @PostMapping("/users/{userId}/enable")
    public ResponseEntity<ApiResponse> enableUser(@PathVariable int userId) {
        log.info("Enable user: userId={}", userId);
        try {
            int rows = adminMapper.enableUser(userId);
            return rows > 0 ? ResponseEntity.ok(new ApiResponse("success", null))
                    : ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("User not found", null));
        } catch (Exception e) {
            log.error("Enable user failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "启用失败"));
        }
    }

    // 内容安全审核 - 查询待审核记录
    @GetMapping("/swaps/review")
    public ResponseEntity<ApiResponse> getSwapsForReview(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        log.info("Query swaps for review: start={}, end={}", startTime, endTime);
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            if (start.isAfter(end)) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "开始时间不能晚于结束时间"));
            }
            var result = adminMapper.getSwapsForReview(start, end);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query swaps for review failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 历史记录管理 - 查询swap记录
    @GetMapping("/swaps")
    public ResponseEntity<ApiResponse> getSwapHistory(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        log.info("Query swap history: userId={}, type={}, start={}, end={}", userId, type, startTime, endTime);
        try {
            LocalDateTime start = startTime != null ? LocalDateTime.parse(startTime, formatter) : null;
            LocalDateTime end = endTime != null ? LocalDateTime.parse(endTime, formatter) : null;
            if (start != null && end != null && start.isAfter(end)) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "开始时间不能晚于结束时间"));
            }
            var result = adminMapper.getSwapHistory(userId, type, start, end);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query swap history failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 历史记录管理 - 删除单条swap记录
    @DeleteMapping("/swaps/{swapId}")
    public ResponseEntity<ApiResponse> deleteSwapRecord(@PathVariable int swapId) {
        log.info("Delete swap record: swapId={}", swapId);
        try {
            int rows = adminMapper.deleteSwapRecord(swapId);
            return rows > 0 ? ResponseEntity.ok(new ApiResponse("success", null))
                    : ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Swap not found", null));
        } catch (Exception e) {
            log.error("Delete swap record failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "删除失败"));
        }
    }

    // 历史记录管理 - 批量删除swap记录
    @DeleteMapping("/swaps/batch")
    public ResponseEntity<ApiResponse> deleteBatchSwapRecords(@RequestBody List<Integer> swapIds) {
        log.info("Delete batch swap records: swapIds={}", swapIds);
        try {
            int rows = adminMapper.deleteBatchSwapRecords(swapIds);
            return ResponseEntity.ok(new ApiResponse("Deleted " + rows + " records", null));
        } catch (Exception e) {
            log.error("Delete batch swap records failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "批量删除失败"));
        }
    }

    // 数据统计 - 每日/每周请求量
    @GetMapping("/stats/daily")
    public ResponseEntity<ApiResponse> getDailyRequestStats(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        log.info("Query daily stats: start={}, end={}", startTime, endTime);
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            if (start.isAfter(end)) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "开始时间不能晚于结束时间"));
            }
            var result = adminMapper.getDailyRequestStats(start, end);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query daily stats failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 数据统计 - 异常用户
    @GetMapping("/users/abnormal")
    public ResponseEntity<ApiResponse> getAbnormalUsers(
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam int threshold) {
        log.info("Query abnormal users: start={}, end={}, threshold={}", startTime, endTime, threshold);
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            if (start.isAfter(end)) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "开始时间不能晚于结束时间"));
            }
            var result = adminMapper.getAbnormalUsers(start, end, threshold);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query abnormal users failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 用户管理 - 查询所有用户
    @GetMapping("/users")
    public ResponseEntity<ApiResponse> getAllUsers() {
        log.info("Query all users");
        try {
            var result = adminMapper.getAllUsers();
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (Exception e) {
            log.error("Query all users failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 用户管理 - 按条件筛选用户
    @GetMapping("/users/condition")
    public ResponseEntity<ApiResponse> getUsersByCondition(
            @RequestParam(defaultValue = "false") boolean isZeroQuota,
            @RequestParam(defaultValue = "false") boolean isNewUser,
            @RequestParam(required = false) String startTime) {
        log.info("Query users by condition: isZeroQuota={}, isNewUser={}, startTime={}", isZeroQuota, isNewUser, startTime);
        try {
            LocalDateTime start = startTime != null ? LocalDateTime.parse(startTime, formatter) : null;
            var result = adminMapper.getUsersByCondition(isZeroQuota, isNewUser, start);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query users by condition failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 频率限制 - 检查用户请求频率（修复版本）
    @GetMapping("/users/{userId}/rate-limit")
    public ResponseEntity<ApiResponse> checkRateLimit(
            @PathVariable int userId,
            @RequestParam String startTime,
            @RequestParam String endTime) {
        log.info("Check rate limit: userId={}, start={}, end={}", userId, startTime, endTime);
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            if (start.isAfter(end)) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "开始时间不能晚于结束时间"));
            }
            var swaps = adminMapper.getUserSwapTrace(userId, start, end);
            int requestCount = swaps.size();
            int rateLimit = 5; // 每分钟5次限制
            if (requestCount > rateLimit) {
                log.warn("User {} exceeded rate limit: {} requests in period", userId, requestCount);
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .body(new ApiResponse("error", "请求频率超出限制，最大允许 " + rateLimit + " 次"));
            }
            return ResponseEntity.ok(new ApiResponse("success", "请求数: " + requestCount));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Check rate limit failed for userId={}", userId, e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 用户注册数量
    @GetMapping("/users/count")
    public ResponseEntity<ApiResponse> getUserCount() {
        try {
            int count = userMapper.getUserCount();
            return ResponseEntity.ok(new ApiResponse("success", count));
        } catch (Exception e) {
            log.error("Query user count failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 用户访问量
    @GetMapping("/visits")
    public ResponseEntity<ApiResponse> getVisits() {
        try {
            int visits = visitsMapper.getVisits();
            return ResponseEntity.ok(new ApiResponse("success", visits));
        } catch (Exception e) {
            log.error("Query visits failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 总换脸次数统计
    @GetMapping("/totalSwaps")
    public ResponseEntity<ApiResponse> getTotalSwaps() {
        try {
            int totalSwaps = swapMapper.getSwapCount();
            return ResponseEntity.ok(new ApiResponse("success", totalSwaps));
        } catch (Exception e) {
            log.error("Query total swaps failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 总AI生成图片次数
    @GetMapping("/totalAiGenImg")
    public ResponseEntity<ApiResponse> getTotalAiGenImg() {
        try {
            int totalAiGenImg = swapMapper.getAiGenImgCount();
            return ResponseEntity.ok(new ApiResponse("success", totalAiGenImg));
        } catch (Exception e) {
            log.error("Query total AI generated images failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 增加一个访问量
    @RequestMapping("/addOneVisit")
    public ResponseEntity<ApiResponse> addOneVisit() {
        try {
            visitsMapper.updateVisits();
            return ResponseEntity.ok(new ApiResponse("success", 1));
        } catch (Exception e) {
            log.error("Add visit failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "更新失败"));
        }
    }

    // 数据统计 - 当天活跃用户
    @GetMapping("/stats/dau")
    public ResponseEntity<ApiResponse> getDailyActiveUsers(@RequestParam String targetDate) {
        log.info("Query daily active users: targetDate={}", targetDate);
        try {
            LocalDateTime date = LocalDateTime.parse(targetDate, formatter);
            Long result = adminMapper.getDailyActiveUsers(date);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query daily active users failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 数据统计 - 按日期统计多天的日活跃量
    @GetMapping("/stats/dau/trend")
    public ResponseEntity<ApiResponse> getDailyActiveUsersTrend(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        log.info("Query daily active users trend: start={}, end={}", startTime, endTime);
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            if (start.isAfter(end)) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "开始时间不能晚于结束时间"));
            }
            var result = adminMapper.getDailyActiveUsersTrend(start, end);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query daily active users trend failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 数据统计 - 按用户统计某天的活跃情况
    @GetMapping("/stats/users/activity")
    public ResponseEntity<ApiResponse> getUserActivityByDate(@RequestParam String targetDate) {
        log.info("Query user activity by date: targetDate={}", targetDate);
        try {
            LocalDateTime date = LocalDateTime.parse(targetDate, formatter);
            var result = adminMapper.getUserActivityByDate(date);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query user activity by date failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 数据统计 - 按类型统计日活跃用户
    @GetMapping("/stats/dau/type")
    public ResponseEntity<ApiResponse> getDailyActiveUsersByType(@RequestParam String targetDate) {
        log.info("Query daily active users by type: targetDate={}", targetDate);
        try {
            LocalDateTime date = LocalDateTime.parse(targetDate, formatter);
            var result = adminMapper.getDailyActiveUsersByType(date);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query daily active users by type failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 数据统计 - 按小时统计某天活跃分布
    @GetMapping("/stats/dau/hourly")
    public ResponseEntity<ApiResponse> getDailyActiveUsersHourly(@RequestParam String targetDate) {
        log.info("Query daily active users hourly: targetDate={}", targetDate);
        try {
            LocalDateTime date = LocalDateTime.parse(targetDate, formatter);
            var result = adminMapper.getDailyActiveUsersHourly(date);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query daily active users hourly failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 数据统计 - 次日留存率
    @GetMapping("/stats/retention/next-day")
    public ResponseEntity<ApiResponse> getNextDayRetention(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        log.info("Query next day retention: start={}, end={}", startTime, endTime);
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            if (start.isAfter(end)) {
                return ResponseEntity.badRequest().body(new ApiResponse("error", "开始时间不能晚于结束时间"));
            }
            var result = adminMapper.getNextDayRetention(start, end);
            return ResponseEntity.ok(new ApiResponse("success", result));
        } catch (DateTimeParseException e) {
            log.error("Time format error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    new ApiResponse("error", "时间格式错误，请使用: " + formatter.toString())
            );
        } catch (Exception e) {
            log.error("Query next day retention failed", e);
            return ResponseEntity.internalServerError().body(new ApiResponse("error", "查询失败"));
        }
    }

    // 统一响应格式
    @Data
    static class ApiResponse {
        private String status;
        private Object data;

        ApiResponse(String status, Object data) {
            this.status = status;
            this.data = data;
        }
    }
}
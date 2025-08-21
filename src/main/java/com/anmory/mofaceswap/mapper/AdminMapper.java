package com.anmory.mofaceswap.mapper;

import com.anmory.mofaceswap.model.Swap;
import com.anmory.mofaceswap.model.User;
import lombok.Data;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Anmory
 * @description MyBatis Mapper for admin operations
 * @date 2025-08-20
 */
@Mapper
public interface AdminMapper {

    // 用户行为监控 - 统计接口请求量
    @Select("""
            SELECT type, COUNT(*) as request_count
            FROM swap
            WHERE create_at >= #{startTime} AND create_at <= #{endTime}
            GROUP BY type
            """)
    List<RequestCount> getRequestFrequency(@Param("startTime") LocalDateTime startTime,
                                           @Param("endTime") LocalDateTime endTime);

    // 用户行为监控 - 用户操作轨迹
    @Select("""
            SELECT *
            FROM swap
            WHERE user_id = #{userId}
            AND create_at >= #{startTime} AND create_at <= #{endTime}
            ORDER BY create_at DESC
            """)
    List<Swap> getUserSwapTrace(@Param("userId") int userId,
                                @Param("startTime") LocalDateTime startTime,
                                @Param("endTime") LocalDateTime endTime);

    // 次数限制管理 - 全局修改次数
    @Update("""
            UPDATE user
            SET daily_face_swap_left = #{faceSwap},
                daily_video_swap_left = #{videoSwap},
                daily_multi_swap_left = #{multiSwap},
                daily_batch_swap_left = #{batchSwap},
                daily_gen_img_left = #{genImg}
            """)
    int updateGlobalLimits(@Param("faceSwap") int faceSwap,
                           @Param("videoSwap") int videoSwap,
                           @Param("multiSwap") int multiSwap,
                           @Param("batchSwap") int batchSwap,
                           @Param("genImg") int genImg);

    // 次数限制管理 - 修改单个用户次数
    @Update("""
            UPDATE user
            SET daily_face_swap_left = #{faceSwap},
                daily_video_swap_left = #{videoSwap},
                daily_multi_swap_left = #{multiSwap},
                daily_batch_swap_left = #{batchSwap},
                daily_gen_img_left = #{genImg}
            WHERE user_id = #{userId}
            """)
    int updateUserLimits(@Param("userId") int userId,
                         @Param("faceSwap") int faceSwap,
                         @Param("videoSwap") int videoSwap,
                         @Param("multiSwap") int multiSwap,
                         @Param("batchSwap") int batchSwap,
                         @Param("genImg") int genImg);

    // 次数限制管理 - 重置用户次数
    @Update("""
            UPDATE user
            SET daily_face_swap_left = 20,
                daily_video_swap_left = 8,
                daily_multi_swap_left = 8,
                daily_batch_swap_left = 3,
                daily_gen_img_left = 50
            WHERE user_id = #{userId}
            """)
    int resetUserLimits(@Param("userId") int userId);

    // 设备/IP封禁 - 禁用用户
    @Update("""
            UPDATE user
            SET daily_face_swap_left = 0,
                daily_video_swap_left = 0,
                daily_multi_swap_left = 0,
                daily_batch_swap_left = 0,
                daily_gen_img_left = 0
            WHERE user_id = #{userId}
            """)
    int disableUser(@Param("userId") int userId);

    // 设备/IP封禁 - 启用用户
    @Update("""
            UPDATE user
            SET daily_face_swap_left = 20,
                daily_video_swap_left = 8,
                daily_multi_swap_left = 8,
                daily_batch_swap_left = 3,
                daily_gen_img_left = 50
            WHERE user_id = #{userId}
            """)
    int enableUser(@Param("userId") int userId);

    // 内容安全审核 - 查询待审核记录
    @Select("""
            SELECT *
            FROM swap
            WHERE swap_path IS NOT NULL
            AND create_at >= #{startTime} AND create_at <= #{endTime}
            ORDER BY create_at DESC
            """)
    List<Swap> getSwapsForReview(@Param("startTime") LocalDateTime startTime,
                                 @Param("endTime") LocalDateTime endTime);

    // 历史记录管理 - 查询swap记录
    @Select("""
            SELECT *
            FROM swap
            WHERE (#{userId} IS NULL OR user_id = #{userId})
            AND (#{type} IS NULL OR type = #{type})
            AND (#{startTime} IS NULL OR create_at >= #{startTime})
            AND (#{endTime} IS NULL OR create_at <= #{endTime})
            ORDER BY create_at DESC
            """)
    List<Swap> getSwapHistory(@Param("userId") Integer userId,
                              @Param("type") String type,
                              @Param("startTime") LocalDateTime startTime,
                              @Param("endTime") LocalDateTime endTime);

    // 历史记录管理 - 删除单条swap记录
    @Delete("DELETE FROM swap WHERE swap_id = #{swapId}")
    int deleteSwapRecord(@Param("swapId") int swapId);

    // 历史记录管理 - 批量删除swap记录
    @Delete("""
            DELETE FROM swap
            WHERE swap_id IN (#{swapIds})
            """)
    int deleteBatchSwapRecords(@Param("swapIds") List<Integer> swapIds);

    // 数据统计 - 每日/每周请求量
    @Select("""
            SELECT DATE(create_at) as request_date, type, COUNT(*) as request_count
            FROM swap
            WHERE create_at >= #{startTime} AND create_at <= #{endTime}
            GROUP BY DATE(create_at), type
            """)
    List<DailyRequestStats> getDailyRequestStats(@Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime);

    // 数据统计 - 异常用户
    @Select("""
            SELECT u.user_id, u.daily_face_swap_left, u.daily_multi_swap_left,
                   u.daily_video_swap_left, u.daily_batch_swap_left, u.daily_gen_img_left,
                   COUNT(s.swap_id) as swap_count
            FROM user u LEFT JOIN swap s ON u.user_id = s.user_id
            WHERE s.create_at >= #{startTime} AND s.create_at <= #{endTime}
            GROUP BY u.user_id
            HAVING swap_count > #{threshold}
            """)
    List<UserSwapStats> getAbnormalUsers(@Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime,
                                         @Param("threshold") int threshold);

    // 用户管理 - 查询所有用户
    @Select("SELECT * FROM user ORDER BY create_at DESC")
    List<User> getAllUsers();

    // 用户管理 - 按条件筛选用户
    @Select("""
            SELECT *
            FROM user
            WHERE (#{isZeroQuota} = false OR
                   (daily_face_swap_left = 0 OR daily_multi_swap_left = 0 OR
                    daily_video_swap_left = 0 OR daily_batch_swap_left = 0 OR
                    daily_gen_img_left = 0))
            AND (#{isNewUser} = false OR create_at >= #{startTime})
            ORDER BY create_at DESC
            """)
    List<User> getUsersByCondition(@Param("isZeroQuota") boolean isZeroQuota,
                                   @Param("isNewUser") boolean isNewUser,
                                   @Param("startTime") LocalDateTime startTime);

    // 统计一天的用户量 - 当天活跃用户
    @Select("""
            SELECT COUNT(DISTINCT user_id) AS dau
            FROM swap
            WHERE DATE(create_at) = #{targetDate}
            """)
    Long getDailyActiveUsers(@Param("targetDate") LocalDateTime targetDate);

    // 统计一天的用户量 - 按日期统计多天的日活跃量
    @Select("""
            SELECT DATE(create_at) AS active_date, COUNT(DISTINCT user_id) AS dau
            FROM swap
            WHERE create_at >= #{startTime} AND create_at <= #{endTime}
            GROUP BY DATE(create_at)
            ORDER BY active_date
            """)
    List<DailyActiveUsers> getDailyActiveUsersTrend(@Param("startTime") LocalDateTime startTime,
                                                    @Param("endTime") LocalDateTime endTime);

    // 统计一天的用户量 - 按用户统计某天的活跃情况
    @Select("""
            SELECT user_id, COUNT(*) AS swap_count
            FROM swap
            WHERE DATE(create_at) = #{targetDate}
            GROUP BY user_id
            """)
    List<UserActivity> getUserActivityByDate(@Param("targetDate") LocalDateTime targetDate);

    // 数据统计 - 按类型统计日活跃用户
    @Select("""
            SELECT type, COUNT(DISTINCT user_id) AS dau
            FROM swap
            WHERE DATE(create_at) = #{targetDate}
            GROUP BY type
            """)
    List<TypeActiveUsers> getDailyActiveUsersByType(@Param("targetDate") LocalDateTime targetDate);

    // 数据统计 - 按小时统计某天活跃分布
    @Select("""
            SELECT HOUR(create_at) AS active_hour, COUNT(DISTINCT user_id) AS dau
            FROM swap
            WHERE DATE(create_at) = #{targetDate}
            GROUP BY HOUR(create_at)
            ORDER BY active_hour
            """)
    List<HourlyActiveUsers> getDailyActiveUsersHourly(@Param("targetDate") LocalDateTime targetDate);

    // 数据统计 - 次日留存率
    @Select("""
            SELECT DATE(s1.create_at) AS active_date,
                   COUNT(DISTINCT s1.user_id) AS new_users,
                   COUNT(DISTINCT s2.user_id) AS retained_users,
                   (COUNT(DISTINCT s2.user_id) / COUNT(DISTINCT s1.user_id)) * 100 AS retention_rate
            FROM swap s1
            LEFT JOIN swap s2
            ON s1.user_id = s2.user_id
            AND DATE(s2.create_at) = DATE(s1.create_at) + INTERVAL 1 DAY
            WHERE DATE(s1.create_at) >= #{startTime}
            AND DATE(s1.create_at) <= #{endTime}
            AND NOT EXISTS (
                SELECT 1 FROM swap s0
                WHERE s0.user_id = s1.user_id
                AND s0.create_at < s1.create_at
            )
            GROUP BY DATE(s1.create_at)
            ORDER BY active_date
            """)
    List<RetentionStats> getNextDayRetention(@Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime);
}

// 辅助实体类
@Data
class RequestCount {
    private String type;
    private Long requestCount;
}

@Data
class DailyRequestStats {
    private LocalDateTime requestDate;
    private String type;
    private Long requestCount;
}

@Data
class UserSwapStats {
    private Integer userId;
    private Integer dailyFaceSwapLeft;
    private Integer dailyVideoSwapLeft;
    private Integer dailyMultiSwapLeft;
    private Integer dailyBatchSwapLeft;
    private Integer dailyGenImgLeft;
    private Long swapCount;
}

@Data
class DailyActiveUsers {
    private LocalDateTime activeDate;
    private Long dau;
}

@Data
class UserActivity {
    private Integer userId;
    private Long swapCount;
}

@Data
class TypeActiveUsers {
    private String type;
    private Long dau;
}

@Data
class HourlyActiveUsers {
    private Integer activeHour;
    private Long dau;
}

@Data
class RetentionStats {
    private LocalDateTime activeDate;
    private Long newUsers;
    private Long retainedUsers;
    private Double retentionRate;
}
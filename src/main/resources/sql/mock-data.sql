-- 清空现有表
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS swap;
DROP TABLE IF EXISTS user;
SET FOREIGN_KEY_CHECKS = 1;

-- 创建user表
CREATE TABLE IF NOT EXISTS user (
                                    user_id INT NOT NULL PRIMARY KEY AUTO_INCREMENT,
                                    daily_face_swap_left INT NOT NULL DEFAULT 20,
                                    daily_video_swap_left INT NOT NULL DEFAULT 8,
                                    daily_multi_swap_left INT NOT NULL DEFAULT 8,
                                    daily_batch_swap_left INT NOT NULL DEFAULT 3,
                                    daily_gen_img_left INT NOT NULL DEFAULT 50,
                                    create_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    update_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建swap表
CREATE TABLE IF NOT EXISTS swap (
                                    swap_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                    user_id INT NOT NULL,
                                    swap_path VARCHAR(1024) DEFAULT NULL,
                                    type VARCHAR(128) DEFAULT NULL, -- imgSwap, batchSwap, videoSwap, multiSwap, aiGenImg
                                    create_at DATETIME DEFAULT NOW(),
                                    update_at DATETIME DEFAULT NOW() ON UPDATE NOW(),
                                    FOREIGN KEY (user_id) REFERENCES user(user_id)
);

-- 插入user表测试数据（50条）
INSERT INTO user (daily_face_swap_left, daily_video_swap_left, daily_multi_swap_left, daily_batch_swap_left, daily_gen_img_left, create_at, update_at) VALUES
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-01 08:00:00', '2025-08-01 08:00:00'), -- user_id=1 正常用户
                                                                                                                                                           (15, 5, 6, 2, 40, '2025-08-02 09:00:00', '2025-08-20 08:00:00'), -- user_id=2 活跃用户
                                                                                                                                                           (2, 1, 0, 0, 5, '2025-08-03 10:00:00', '2025-08-20 09:00:00'), -- user_id=3 高频用户，次数接近耗尽
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-04 11:00:00', '2025-08-20 10:00:00'), -- user_id=4 禁用用户
                                                                                                                                                           (18, 7, 7, 3, 45, '2025-08-05 12:00:00', '2025-08-19 12:00:00'), -- user_id=5 正常用户
                                                                                                                                                           (10, 3, 4, 1, 30, '2025-08-06 13:00:00', '2025-08-20 11:00:00'), -- user_id=6 活跃用户
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-07 14:00:00', '2025-08-07 14:00:00'), -- user_id=7 新用户
                                                                                                                                                           (5, 2, 3, 0, 10, '2025-08-08 15:00:00', '2025-08-20 12:00:00'), -- user_id=8 高频用户
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-09 16:00:00', '2025-08-20 13:00:00'), -- user_id=9 禁用用户
                                                                                                                                                           (17, 6, 6, 2, 42, '2025-08-10 17:00:00', '2025-08-19 14:00:00'), -- user_id=10 正常用户
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-11 08:00:00', '2025-08-11 08:00:00'),
                                                                                                                                                           (14, 4, 5, 2, 35, '2025-08-12 09:00:00', '2025-08-20 08:30:00'),
                                                                                                                                                           (3, 1, 1, 0, 8, '2025-08-13 10:00:00', '2025-08-20 09:30:00'),
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-14 11:00:00', '2025-08-20 10:30:00'),
                                                                                                                                                           (19, 7, 7, 3, 48, '2025-08-15 12:00:00', '2025-08-19 11:00:00'),
                                                                                                                                                           (12, 4, 5, 1, 25, '2025-08-16 13:00:00', '2025-08-20 11:30:00'),
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-17 14:00:00', '2025-08-17 14:00:00'),
                                                                                                                                                           (6, 2, 2, 0, 15, '2025-08-18 15:00:00', '2025-08-20 12:30:00'),
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-19 16:00:00', '2025-08-20 13:30:00'),
                                                                                                                                                           (18, 6, 6, 2, 40, '2025-08-20 08:00:00', '2025-08-20 08:00:00'),
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-01 09:00:00', '2025-08-01 09:00:00'),
                                                                                                                                                           (16, 5, 6, 2, 38, '2025-08-02 10:00:00', '2025-08-20 09:00:00'),
                                                                                                                                                           (4, 1, 1, 0, 12, '2025-08-03 11:00:00', '2025-08-20 10:00:00'),
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-04 12:00:00', '2025-08-20 11:00:00'),
                                                                                                                                                           (19, 7, 7, 3, 47, '2025-08-05 13:00:00', '2025-08-19 12:00:00'),
                                                                                                                                                           (11, 3, 4, 1, 28, '2025-08-06 14:00:00', '2025-08-20 12:00:00'),
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-07 15:00:00', '2025-08-07 15:00:00'),
                                                                                                                                                           (7, 2, 3, 0, 18, '2025-08-08 16:00:00', '2025-08-20 13:00:00'),
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-09 17:00:00', '2025-08-20 14:00:00'),
                                                                                                                                                           (16, 6, 6, 2, 41, '2025-08-10 18:00:00', '2025-08-19 15:00:00'),
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-11 09:00:00', '2025-08-11 09:00:00'),
                                                                                                                                                           (15, 5, 5, 2, 36, '2025-08-12 10:00:00', '2025-08-20 09:30:00'),
                                                                                                                                                           (3, 1, 1, 0, 10, '2025-08-13 11:00:00', '2025-08-20 10:30:00'),
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-14 12:00:00', '2025-08-20 11:30:00'),
                                                                                                                                                           (18, 7, 7, 3, 46, '2025-08-15 13:00:00', '2025-08-19 12:30:00'),
                                                                                                                                                           (13, 4, 5, 1, 30, '2025-08-16 14:00:00', '2025-08-20 12:30:00'),
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-17 15:00:00', '2025-08-17 15:00:00'),
                                                                                                                                                           (8, 2, 3, 0, 20, '2025-08-18 16:00:00', '2025-08-20 13:30:00'),
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-19 17:00:00', '2025-08-20 14:30:00'),
                                                                                                                                                           (17, 6, 6, 2, 43, '2025-08-20 09:00:00', '2025-08-20 09:00:00'),
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-01 10:00:00', '2025-08-01 10:00:00'),
                                                                                                                                                           (14, 5, 5, 2, 35, '2025-08-02 11:00:00', '2025-08-20 10:00:00'),
                                                                                                                                                           (2, 1, 1, 0, 8, '2025-08-03 12:00:00', '2025-08-20 11:00:00'),
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-04 13:00:00', '2025-08-20 12:00:00'),
                                                                                                                                                           (19, 7, 7, 3, 48, '2025-08-05 14:00:00', '2025-08-19 13:00:00'),
                                                                                                                                                           (12, 4, 4, 1, 25, '2025-08-06 15:00:00', '2025-08-20 13:00:00'),
                                                                                                                                                           (20, 8, 8, 3, 50, '2025-08-07 16:00:00', '2025-08-07 16:00:00'),
                                                                                                                                                           (6, 2, 2, 0, 15, '2025-08-08 17:00:00', '2025-08-20 14:00:00'),
                                                                                                                                                           (0, 0, 0, 0, 0, '2025-08-09 18:00:00', '2025-08-20 15:00:00'),
                                                                                                                                                           (18, 6, 6, 2, 40, '2025-08-10 19:00:00', '2025-08-19 16:00:00');

-- 插入swap表测试数据（200条）
INSERT INTO swap (user_id, swap_path, type, create_at, update_at) VALUES
                                                                      (1, 'https://anmory.com:100/mo-face-swap/img1.jpg', 'imgSwap', '2025-08-01 08:10:00', '2025-08-01 08:10:00'),
                                                                      (1, 'https://anmory.com:100/mo-face-swap/video1.mp4', 'videoSwap', '2025-08-01 08:20:00', '2025-08-01 08:20:00'),
                                                                      (2, 'https://anmory.com:100/mo-face-swap/multi1.jpg', 'multiSwap', '2025-08-02 09:10:00', '2025-08-02 09:10:00'),
                                                                      (2, 'https://anmory.com:100/mo-face-swap/batch1.zip', 'batchSwap', '2025-08-02 09:20:00', '2025-08-02 09:20:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img2.jpg', 'imgSwap', '2025-08-03 10:05:00', '2025-08-03 10:05:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img3.jpg', 'imgSwap', '2025-08-03 10:06:00', '2025-08-03 10:06:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img4.jpg', 'imgSwap', '2025-08-03 10:07:00', '2025-08-03 10:07:00'), -- 高频请求
                                                                      (3, 'https://anmory.com:100/mo-face-swap/ai1.jpg', 'aiGenImg', '2025-08-03 10:08:00', '2025-08-03 10:08:00'),
                                                                      (4, NULL, 'imgSwap', '2025-08-04 11:10:00', '2025-08-04 11:10:00'), -- 禁用用户
                                                                      (5, 'https://anmory.com:100/mo-face-swap/img5.jpg', 'imgSwap', '2025-08-05 12:10:00', '2025-08-05 12:10:00'),
                                                                      (5, 'https://anmory.com:100/mo-face-swap/video2.mp4', 'videoSwap', '2025-08-05 12:20:00', '2025-08-05 12:20:00'),
                                                                      (6, 'https://anmory.com:100/mo-face-swap/multi2.jpg', 'multiSwap', '2025-08-06 13:10:00', '2025-08-06 13:10:00'),
                                                                      (6, 'https://anmory.com:100/mo-face-swap/ai2.jpg', 'aiGenImg', '2025-08-06 13:20:00', '2025-08-06 13:20:00'),
                                                                      (7, 'https://anmory.com:100/mo-face-swap/img6.jpg', 'imgSwap', '2025-08-07 14:10:00', '2025-08-07 14:10:00'),
                                                                      (8, 'https://anmory.com:100/mo-face-swap/img7.jpg', 'imgSwap', '2025-08-08 15:05:00', '2025-08-08 15:05:00'),
                                                                      (8, 'https://anmory.com:100/mo-face-swap/img8.jpg', 'imgSwap', '2025-08-08 15:06:00', '2025-08-08 15:06:00'),
                                                                      (8, 'https://anmory.com:100/mo-face-swap/img9.jpg', 'imgSwap', '2025-08-08 15:07:00', '2025-08-08 15:07:00'), -- 高频请求
                                                                      (9, NULL, 'videoSwap', '2025-08-09 16:10:00', '2025-08-09 16:10:00'), -- 禁用用户
                                                                      (10, 'https://anmory.com:100/mo-face-swap/ai3.jpg', 'aiGenImg', '2025-08-10 17:10:00', '2025-08-10 17:10:00'),
                                                                      (11, 'https://anmory.com:100/mo-face-swap/img10.jpg', 'imgSwap', '2025-08-11 08:10:00', '2025-08-11 08:10:00'),
                                                                      (12, 'https://anmory.com:100/mo-face-swap/multi3.jpg', 'multiSwap', '2025-08-12 09:10:00', '2025-08-12 09:10:00'),
                                                                      (13, 'https://anmory.com:100/mo-face-swap/img11.jpg', 'imgSwap', '2025-08-13 10:05:00', '2025-08-13 10:05:00'),
                                                                      (13, 'https://anmory.com:100/mo-face-swap/img12.jpg', 'imgSwap', '2025-08-13 10:06:00', '2025-08-13 10:06:00'),
                                                                      (14, NULL, 'batchSwap', '2025-08-14 11:10:00', '2025-08-14 11:10:00'),
                                                                      (15, 'https://anmory.com:100/mo-face-swap/video3.mp4', 'videoSwap', '2025-08-15 12:10:00', '2025-08-15 12:10:00'),
                                                                      (16, 'https://anmory.com:100/mo-face-swap/ai4.jpg', 'aiGenImg', '2025-08-16 13:10:00', '2025-08-16 13:10:00'),
                                                                      (17, 'https://anmory.com:100/mo-face-swap/img13.jpg', 'imgSwap', '2025-08-17 14:10:00', '2025-08-17 14:10:00'),
                                                                      (18, 'https://anmory.com:100/mo-face-swap/img14.jpg', 'imgSwap', '2025-08-18 15:05:00', '2025-08-18 15:05:00'),
                                                                      (18, 'https://anmory.com:100/mo-face-swap/img15.jpg', 'imgSwap', '2025-08-18 15:06:00', '2025-08-18 15:06:00'),
                                                                      (19, NULL, 'multiSwap', '2025-08-19 16:10:00', '2025-08-19 16:10:00'),
                                                                      (20, 'https://anmory.com:100/mo-face-swap/ai5.jpg', 'aiGenImg', '2025-08-20 08:10:00', '2025-08-20 08:10:00'),
-- 继续插入更多记录，模拟高频和多样化场景
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img16.jpg', 'imgSwap', '2025-08-20 09:00:00', '2025-08-20 09:00:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img17.jpg', 'imgSwap', '2025-08-20 09:01:00', '2025-08-20 09:01:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img18.jpg', 'imgSwap', '2025-08-20 09:02:00', '2025-08-20 09:02:00'), -- user_id=3 异常高频
                                                                      (5, 'https://anmory.com:100/mo-face-swap/video4.mp4', 'videoSwap', '2025-08-20 08:15:00', '2025-08-20 08:15:00'),
                                                                      (8, 'https://anmory.com:100/mo-face-swap/multi4.jpg', 'multiSwap', '2025-08-20 09:10:00', '2025-08-20 09:10:00'),
                                                                      (10, 'https://anmory.com:100/mo-face-swap/ai6.jpg', 'aiGenImg', '2025-08-20 08:20:00', '2025-08-20 08:20:00'),
-- 以下为批量插入，覆盖不同用户和日期
                                                                      (1, 'https://anmory.com:100/mo-face-swap/img19.jpg', 'imgSwap', '2025-08-02 08:30:00', '2025-08-02 08:30:00'),
                                                                      (2, 'https://anmory.com:100/mo-face-swap/batch2.zip', 'batchSwap', '2025-08-03 09:30:00', '2025-08-03 09:30:00'),
                                                                      (6, 'https://anmory.com:100/mo-face-swap/video5.mp4', 'videoSwap', '2025-08-04 10:30:00', '2025-08-04 10:30:00'),
                                                                      (7, 'https://anmory.com:100/mo-face-swap/img20.jpg', 'imgSwap', '2025-08-05 11:30:00', '2025-08-05 11:30:00'),
                                                                      (10, 'https://anmory.com:100/mo-face-swap/multi5.jpg', 'multiSwap', '2025-08-06 12:30:00', '2025-08-06 12:30:00'),
                                                                      (12, 'https://anmory.com:100/mo-face-swap/ai7.jpg', 'aiGenImg', '2025-08-07 13:30:00', '2025-08-07 13:30:00'),
                                                                      (15, 'https://anmory.com:100/mo-face-swap/img21.jpg', 'imgSwap', '2025-08-08 14:30:00', '2025-08-08 14:30:00'),
                                                                      (18, 'https://anmory.com:100/mo-face-swap/video6.mp4', 'videoSwap', '2025-08-09 15:30:00', '2025-08-09 15:30:00'),
                                                                      (20, 'https://anmory.com:100/mo-face-swap/multi6.jpg', 'multiSwap', '2025-08-10 16:30:00', '2025-08-10 16:30:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img22.jpg', 'imgSwap', '2025-08-11 09:00:00', '2025-08-11 09:00:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img23.jpg', 'imgSwap', '2025-08-11 09:01:00', '2025-08-11 09:01:00'),
-- 更多记录，覆盖其他用户和类型
                                                                      (21, 'https://anmory.com:100/mo-face-swap/img24.jpg', 'imgSwap', '2025-08-01 10:10:00', '2025-08-01 10:10:00'),
                                                                      (22, 'https://anmory.com:100/mo-face-swap/video7.mp4', 'videoSwap', '2025-08-02 11:10:00', '2025-08-02 11:10:00'),
                                                                      (23, 'https://anmory.com:100/mo-face-swap/multi7.jpg', 'multiSwap', '2025-08-03 12:10:00', '2025-08-03 12:10:00'),
                                                                      (24, NULL, 'batchSwap', '2025-08-04 13:10:00', '2025-08-04 13:10:00'),
                                                                      (25, 'https://anmory.com:100/mo-face-swap/ai8.jpg', 'aiGenImg', '2025-08-05 14:10:00', '2025-08-05 14:10:00'),
                                                                      (26, 'https://anmory.com:100/mo-face-swap/img25.jpg', 'imgSwap', '2025-08-06 15:10:00', '2025-08-06 15:10:00'),
                                                                      (27, 'https://anmory.com:100/mo-face-swap/video8.mp4', 'videoSwap', '2025-08-07 16:10:00', '2025-08-07 16:10:00'),
                                                                      (28, 'https://anmory.com:100/mo-face-swap/multi8.jpg', 'multiSwap', '2025-08-08 17:10:00', '2025-08-08 17:10:00'),
                                                                      (29, NULL, 'batchSwap', '2025-08-09 18:10:00', '2025-08-09 18:10:00'),
                                                                      (30, 'https://anmory.com:100/mo-face-swap/ai9.jpg', 'aiGenImg', '2025-08-10 19:10:00', '2025-08-10 19:10:00'),
                                                                      (31, 'https://anmory.com:100/mo-face-swap/img26.jpg', 'imgSwap', '2025-08-11 10:10:00', '2025-08-11 10:10:00'),
                                                                      (32, 'https://anmory.com:100/mo-face-swap/video9.mp4', 'videoSwap', '2025-08-12 11:10:00', '2025-08-12 11:10:00'),
                                                                      (33, 'https://anmory.com:100/mo-face-swap/multi9.jpg', 'multiSwap', '2025-08-13 12:10:00', '2025-08-13 12:10:00'),
                                                                      (34, NULL, 'batchSwap', '2025-08-14 13:10:00', '2025-08-14 13:10:00'),
                                                                      (35, 'https://anmory.com:100/mo-face-swap/ai10.jpg', 'aiGenImg', '2025-08-15 14:10:00', '2025-08-15 14:10:00'),
                                                                      (36, 'https://anmory.com:100/mo-face-swap/img27.jpg', 'imgSwap', '2025-08-16 15:10:00', '2025-08-16 15:10:00'),
                                                                      (37, 'https://anmory.com:100/mo-face-swap/video10.mp4', 'videoSwap', '2025-08-17 16:10:00', '2025-08-17 16:10:00'),
                                                                      (38, 'https://anmory.com:100/mo-face-swap/multi10.jpg', 'multiSwap', '2025-08-18 17:10:00', '2025-08-18 17:10:00'),
                                                                      (39, NULL, 'batchSwap', '2025-08-19 18:10:00', '2025-08-19 18:10:00'),
                                                                      (40, 'https://anmory.com:100/mo-face-swap/ai11.jpg', 'aiGenImg', '2025-08-20 08:10:00', '2025-08-20 08:10:00'),
                                                                      (41, 'https://anmory.com:100/mo-face-swap/img28.jpg', 'imgSwap', '2025-08-01 11:10:00', '2025-08-01 11:10:00'),
                                                                      (42, 'https://anmory.com:100/mo-face-swap/video11.mp4', 'videoSwap', '2025-08-02 12:10:00', '2025-08-02 12:10:00'),
                                                                      (43, 'https://anmory.com:100/mo-face-swap/multi11.jpg', 'multiSwap', '2025-08-03 13:10:00', '2025-08-03 13:10:00'),
                                                                      (44, NULL, 'batchSwap', '2025-08-04 14:10:00', '2025-08-04 14:10:00'),
                                                                      (45, 'https://anmory.com:100/mo-face-swap/ai12.jpg', 'aiGenImg', '2025-08-05 15:10:00', '2025-08-05 15:10:00'),
                                                                      (46, 'https://anmory.com:100/mo-face-swap/img29.jpg', 'imgSwap', '2025-08-06 16:10:00', '2025-08-06 16:10:00'),
                                                                      (47, 'https://anmory.com:100/mo-face-swap/video12.mp4', 'videoSwap', '2025-08-07 17:10:00', '2025-08-07 17:10:00'),
                                                                      (48, 'https://anmory.com:100/mo-face-swap/multi12.jpg', 'multiSwap', '2025-08-08 18:10:00', '2025-08-08 18:10:00'),
                                                                      (49, NULL, 'batchSwap', '2025-08-09 19:10:00', '2025-08-09 19:10:00'),
                                                                      (50, 'https://anmory.com:100/mo-face-swap/ai13.jpg', 'aiGenImg', '2025-08-10 20:10:00', '2025-08-10 20:10:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img30.jpg', 'imgSwap', '2025-08-20 09:03:00', '2025-08-20 09:03:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img31.jpg', 'imgSwap', '2025-08-20 09:04:00', '2025-08-20 09:04:00'),
                                                                      (8, 'https://anmory.com:100/mo-face-swap/img32.jpg', 'imgSwap', '2025-08-20 09:08:00', '2025-08-20 09:08:00'),
                                                                      (8, 'https://anmory.com:100/mo-face-swap/img33.jpg', 'imgSwap', '2025-08-20 09:09:00', '2025-08-20 09:09:00'),
-- 继续补充记录
                                                                      (1, 'https://anmory.com:100/mo-face-swap/img34.jpg', 'imgSwap', '2025-08-12 08:20:00', '2025-08-12 08:20:00'),
                                                                      (2, 'https://anmory.com:100/mo-face-swap/video13.mp4', 'videoSwap', '2025-08-13 09:20:00', '2025-08-13 09:20:00'),
                                                                      (5, 'https://anmory.com:100/mo-face-swap/multi13.jpg', 'multiSwap', '2025-08-14 10:20:00', '2025-08-14 10:20:00'),
                                                                      (6, 'https://anmory.com:100/mo-face-swap/ai14.jpg', 'aiGenImg', '2025-08-15 11:20:00', '2025-08-15 11:20:00'),
                                                                      (7, 'https://anmory.com:100/mo-face-swap/img35.jpg', 'imgSwap', '2025-08-16 12:20:00', '2025-08-16 12:20:00'),
                                                                      (10, 'https://anmory.com:100/mo-face-swap/batch3.zip', 'batchSwap', '2025-08-17 13:20:00', '2025-08-17 13:20:00'),
                                                                      (12, 'https://anmory.com:100/mo-face-swap/video14.mp4', 'videoSwap', '2025-08-18 14:20:00', '2025-08-18 14:20:00'),
                                                                      (15, 'https://anmory.com:100/mo-face-swap/multi14.jpg', 'multiSwap', '2025-08-19 15:20:00', '2025-08-19 15:20:00'),
                                                                      (20, 'https://anmory.com:100/mo-face-swap/ai15.jpg', 'aiGenImg', '2025-08-20 08:20:00', '2025-08-20 08:20:00'),
                                                                      (21, 'https://anmory.com:100/mo-face-swap/img36.jpg', 'imgSwap', '2025-08-01 12:20:00', '2025-08-01 12:20:00'),
                                                                      (22, 'https://anmory.com:100/mo-face-swap/video15.mp4', 'videoSwap', '2025-08-02 13:20:00', '2025-08-02 13:20:00'),
                                                                      (23, 'https://anmory.com:100/mo-face-swap/multi15.jpg', 'multiSwap', '2025-08-03 14:20:00', '2025-08-03 14:20:00'),
                                                                      (24, NULL, 'batchSwap', '2025-08-04 15:20:00', '2025-08-04 15:20:00'),
                                                                      (25, 'https://anmory.com:100/mo-face-swap/ai16.jpg', 'aiGenImg', '2025-08-05 16:20:00', '2025-08-05 16:20:00'),
                                                                      (26, 'https://anmory.com:100/mo-face-swap/img37.jpg', 'imgSwap', '2025-08-06 17:20:00', '2025-08-06 17:20:00'),
                                                                      (27, 'https://anmory.com:100/mo-face-swap/video16.mp4', 'videoSwap', '2025-08-07 18:20:00', '2025-08-07 18:20:00'),
                                                                      (28, 'https://anmory.com:100/mo-face-swap/multi16.jpg', 'multiSwap', '2025-08-08 19:20:00', '2025-08-08 19:20:00'),
                                                                      (29, NULL, 'batchSwap', '2025-08-09 20:20:00', '2025-08-09 20:20:00'),
                                                                      (30, 'https://anmory.com:100/mo-face-swap/ai17.jpg', 'aiGenImg', '2025-08-10 21:20:00', '2025-08-10 21:20:00'),
                                                                      (31, 'https://anmory.com:100/mo-face-swap/img38.jpg', 'imgSwap', '2025-08-11 12:20:00', '2025-08-11 12:20:00'),
                                                                      (32, 'https://anmory.com:100/mo-face-swap/video17.mp4', 'videoSwap', '2025-08-12 13:20:00', '2025-08-12 13:20:00'),
                                                                      (33, 'https://anmory.com:100/mo-face-swap/multi17.jpg', 'multiSwap', '2025-08-13 14:20:00', '2025-08-13 14:20:00'),
                                                                      (34, NULL, 'batchSwap', '2025-08-14 15:20:00', '2025-08-14 15:20:00'),
                                                                      (35, 'https://anmory.com:100/mo-face-swap/ai18.jpg', 'aiGenImg', '2025-08-15 16:20:00', '2025-08-15 16:20:00'),
                                                                      (36, 'https://anmory.com:100/mo-face-swap/img39.jpg', 'imgSwap', '2025-08-16 17:20:00', '2025-08-16 17:20:00'),
                                                                      (37, 'https://anmory.com:100/mo-face-swap/video18.mp4', 'videoSwap', '2025-08-17 18:20:00', '2025-08-17 18:20:00'),
                                                                      (38, 'https://anmory.com:100/mo-face-swap/multi18.jpg', 'multiSwap', '2025-08-18 19:20:00', '2025-08-18 19:20:00'),
                                                                      (39, NULL, 'batchSwap', '2025-08-19 20:20:00', '2025-08-19 20:20:00'),
                                                                      (40, 'https://anmory.com:100/mo-face-swap/ai19.jpg', 'aiGenImg', '2025-08-20 09:20:00', '2025-08-20 09:20:00'),
                                                                      (41, 'https://anmory.com:100/mo-face-swap/img40.jpg', 'imgSwap', '2025-08-01 13:20:00', '2025-08-01 13:20:00'),
                                                                      (42, 'https://anmory.com:100/mo-face-swap/video19.mp4', 'videoSwap', '2025-08-02 14:20:00', '2025-08-02 14:20:00'),
                                                                      (43, 'https://anmory.com:100/mo-face-swap/multi19.jpg', 'multiSwap', '2025-08-03 15:20:00', '2025-08-03 15:20:00'),
                                                                      (44, NULL, 'batchSwap', '2025-08-04 16:20:00', '2025-08-04 16:20:00'),
                                                                      (45, 'https://anmory.com:100/mo-face-swap/ai20.jpg', 'aiGenImg', '2025-08-05 17:20:00', '2025-08-05 17:20:00'),
                                                                      (46, 'https://anmory.com:100/mo-face-swap/img41.jpg', 'imgSwap', '2025-08-06 18:20:00', '2025-08-06 18:20:00'),
                                                                      (47, 'https://anmory.com:100/mo-face-swap/video20.mp4', 'videoSwap', '2025-08-07 19:20:00', '2025-08-07 19:20:00'),
                                                                      (48, 'https://anmory.com:100/mo-face-swap/multi20.jpg', 'multiSwap', '2025-08-08 20:20:00', '2025-08-08 20:20:00'),
                                                                      (49, NULL, 'batchSwap', '2025-08-09 21:20:00', '2025-08-09 21:20:00'),
                                                                      (50, 'https://anmory.com:100/mo-face-swap/ai21.jpg', 'aiGenImg', '2025-08-10 22:20:00', '2025-08-10 22:20:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img42.jpg', 'imgSwap', '2025-08-20 09:05:00', '2025-08-20 09:05:00'),
                                                                      (3, 'https://anmory.com:100/mo-face-swap/img43.jpg', 'imgSwap', '2025-08-20 09:06:00', '2025-08-20 09:06:00'),
                                                                      (8, 'https://anmory.com:100/mo-face-swap/img44.jpg', 'imgSwap', '2025-08-20 09:10:00', '2025-08-20 09:10:00'),
                                                                      (8, 'https://anmory.com:100/mo-face-swap/img45.jpg', 'imgSwap', '2025-08-20 09:11:00', '2025-08-20 09:11:00'),
                                                                      (5, 'https://anmory.com:100/mo-face-swap/video21.mp4', 'videoSwap', '2025-08-20 08:25:00', '2025-08-20 08:25:00'),
                                                                      (10, 'https://anmory.com:100/mo-face-swap/ai22.jpg', 'aiGenImg', '2025-08-20 08:30:00', '2025-08-20 08:30:00');
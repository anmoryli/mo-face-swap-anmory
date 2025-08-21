-- 启用事件调度器
SET GLOBAL event_scheduler = ON;

drop trigger if exists before_swap_insert;
drop trigger if exists daily_reset_and_cleanup;

-- 在插入swap表之前检查并扣减每日次数限制的触发器
DELIMITER //
CREATE TRIGGER before_swap_insert
    BEFORE INSERT ON swap
    FOR EACH ROW
BEGIN
    DECLARE user_face_swap_left INT;
    DECLARE user_video_swap_left INT;
    DECLARE user_multi_swap_left INT;
    DECLARE user_batch_swap_left INT;
    DECLARE user_gen_img_left INT;

    -- 获取用户的当前次数限制
    SELECT daily_face_swap_left, daily_video_swap_left, daily_multi_swap_left,
           daily_batch_swap_left, daily_gen_img_left
    INTO user_face_swap_left, user_video_swap_left, user_multi_swap_left,
        user_batch_swap_left, user_gen_img_left
    FROM user
    WHERE user_id = NEW.user_id;

    -- 根据swap类型检查并扣减对应计数器
    IF NEW.type = 'imgSwap' THEN
        IF user_face_swap_left <= 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '每日图片交换次数限制已达上限';
        END IF;
        UPDATE user SET daily_face_swap_left = daily_face_swap_left - 1
        WHERE user_id = NEW.user_id;
    ELSEIF NEW.type = 'videoSwap' THEN
        IF user_video_swap_left <= 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '每日视频交换次数限制已达上限';
        END IF;
        UPDATE user SET daily_video_swap_left = daily_video_swap_left - 1
        WHERE user_id = NEW.user_id;
    ELSEIF NEW.type = 'multiSwap' THEN
        IF user_multi_swap_left <= 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '每日多重交换次数限制已达上限';
        END IF;
        UPDATE user SET daily_multi_swap_left = daily_multi_swap_left - 1
        WHERE user_id = NEW.user_id;
    ELSEIF NEW.type = 'batchSwap' THEN
        IF user_batch_swap_left <= 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '每日批量交换次数限制已达上限';
        END IF;
        UPDATE user SET daily_batch_swap_left = daily_batch_swap_left - 1
        WHERE user_id = NEW.user_id;
    ELSEIF NEW.type = 'aiGenImg' THEN
        IF user_gen_img_left <= 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '每日AI生成图片次数限制已达上限';
        END IF;
        UPDATE user SET daily_gen_img_left = daily_gen_img_left - 1
        WHERE user_id = NEW.user_id;
    ELSE
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '无效的swap类型';
    END IF;
END //
DELIMITER ;

-- 创建定时事件，每天0点重置用户表中的次数限制
DELIMITER //
CREATE EVENT IF NOT EXISTS daily_reset_and_cleanup
    ON SCHEDULE EVERY 1 DAY
        STARTS CURRENT_DATE + INTERVAL 1 DAY
    DO
    BEGIN
        -- 重置所有用户的每日次数限制
        UPDATE user
        SET daily_face_swap_left = 20,
            daily_video_swap_left = 8,
            daily_multi_swap_left = 8,
            daily_batch_swap_left = 3,
            daily_gen_img_left = 50;
    END //
DELIMITER ;
package com.anmory.mofaceswap.mapper;

import com.anmory.mofaceswap.model.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-19 下午10:36
 */

@Mapper
public interface UserMapper {
    @Insert("INSERT INTO user () VALUES ();")
    int createNewUser();

    @Update("UPDATE user SET daily_face_swap_left = daily_face_swap_left - 1 WHERE user_id = #{userId}")
    int updateDailyFaceSwapLeft(Integer userId);

    @Update("UPDATE user SET daily_video_swap_left = daily_video_swap_left - 1 WHERE user_id = #{userId}")
    int updateDailyVideoSwapLeft(Integer userId);

    @Update("UPDATE user SET daily_multi_swap_left = daily_multi_swap_left - 1 WHERE user_id = #{userId}")
    int updateDailyMultiSwapLeft(Integer userId);

    @Update("UPDATE user SET daily_batch_swap_left = daily_batch_swap_left - 1 WHERE user_id = #{userId}")
    int updateDailyBatchSwapLeft(Integer userId);

    @Update("UPDATE user SET daily_gen_img_left = daily_gen_img_left - 1 WHERE user_id = #{userId}")
    int updateDailyGenImgLeft(Integer userId);

    @Select("select user.user_id from user order by create_at desc limit 1")
    int getLastUserId();

    @Select("select * from user where user_id=#{userId}")
    User selectById(Integer userId);

    @Select("select daily_batch_swap_left from user where user_id= #{userId}")
    int getDailyBatchSwapLeft(Integer userId);

    @Select("select daily_gen_img_left from user where user_id= #{userId}")
    int getDailyGenImgLeft(Integer userId);

    @Select("select daily_face_swap_left from user where user_id= #{userId}")
    int getDailyFaceSwapLeft(Integer userId);

    @Select("select daily_video_swap_left from user where user_id= #{userId}")
    int getDailyVideoSwapLeft(Integer userId);

    @Select("select daily_multi_swap_left from user where user_id= #{userId}")
    int getDailyMultiFaceSwapLeft(Integer userId);

    /*
    * for admin to monitor user's behavior
    * */

    @Select("SELECT * FROM user")
    List<User> selectAllUsers();

    @Select("select count(*) from user")
    int getUserCount();
}

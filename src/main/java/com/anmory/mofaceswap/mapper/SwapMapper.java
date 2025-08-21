package com.anmory.mofaceswap.mapper;

import com.anmory.mofaceswap.model.Swap;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @author Anmory/李梦杰
 * @description TODO
 * @date 2025-08-20 上午5:43
 */

@Mapper
public interface SwapMapper {
    @Update("insert into swap (user_id, swap_path, type) VALUES (#{userId}, #{swapPath}, #{type})")
    int updateSwapResult(String swapPath, String type, Integer userId);

    @Select("select * from swap where user_id=#{userId}")
    List<Swap> selectByUserId(Integer userId);

    @Select("select * from swap")
    List<Swap> selectAll();

    @Delete("DELETE FROM swap WHERE swap_id=#{swapId}")
    int deleteOverOneDayById(Integer swapId);

    @Select("SELECT * FROM swap WHERE create_at < NOW() - INTERVAL 1 DAY")
    List<Swap> findAllOverOneDay();

    @Select("select count(*) from swap where type != 'aiGenImg'")
    int getSwapCount();

    @Select("select count(*) from swap where type = 'aiGenImg'")
    int getAiGenImgCount();
}

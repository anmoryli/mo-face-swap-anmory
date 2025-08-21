package com.anmory.mofaceswap.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * @author Anmory/李梦杰
 * @description TODO
 * @date 2025-08-20 下午9:54
 */

@Mapper
public interface VisitsMapper {
    @Select("select visits.total_visits from visits where id = 1")
    int getVisits();

    @Select("update visits set total_visits = total_visits + 1 where id = 1")
    void updateVisits();
}

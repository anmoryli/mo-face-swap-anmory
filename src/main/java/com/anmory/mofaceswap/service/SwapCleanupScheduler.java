package com.anmory.mofaceswap.service;

import com.anmory.mofaceswap.mapper.SwapMapper;
import com.anmory.mofaceswap.model.Swap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

/**
 * @author Anmory
 * @description 定时任务，每5秒重置用户次数并清理过期的swap记录
 * @date 2025-08-20
 */
@Slf4j
@Component
public class SwapCleanupScheduler {
    @Autowired
    private SwapMapper swapMapper;

//    @Scheduled(fixedRate = 5000) // 每5秒执行一次
//    public void test() {
//        log.info("开始执行定时任务..." + System.currentTimeMillis());
//    }

    @Scheduled(fixedRate = 500000) // 每500秒执行一次
    public void SwapCleanupScheduler() {
        log.info("开始执行定时清除超过一天的换脸任务..." + System.currentTimeMillis());
        // 获取超过一天的任务
        List<Swap> swaps = swapMapper.findAllOverOneDay();
        if(!swaps.isEmpty()) {
            // 原始文件删除
            for(Swap swap : swaps) {
                String swapPath = swap.getSwapPath();
                String finalPath = "/usr/local/nginx/files" + swapPath;
                File file = new File(finalPath);
                if(file.exists()) {
                    file.delete();
                }
                // 数据库删除
                swapMapper.deleteOverOneDayById(swap.getSwapId());
            }
        }
    }
}
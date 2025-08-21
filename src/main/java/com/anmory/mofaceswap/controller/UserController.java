package com.anmory.mofaceswap.controller;

import com.anmory.mofaceswap.dto.Result;
import com.anmory.mofaceswap.mapper.SwapMapper;
import com.anmory.mofaceswap.mapper.UserMapper;
import com.anmory.mofaceswap.model.Swap;
import com.anmory.mofaceswap.model.User;
import com.anmory.mofaceswap.service.BusinessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午7:00
 */

@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private BusinessService businessService;
    @Autowired
    private SwapMapper swapMapper;
    @Autowired
    private UserMapper userMapper;

    /*
    * 创建一个新的用户并返回给前端
    * */
    @RequestMapping("/createAndGetNewUser")
    public Result<User> createAndGetNewUser() {
        log.info("创建一个新的用户并返回给前端");
        return Result.success(businessService.createNewUser());
    }

    @RequestMapping("/getUserById")
    public Result<List<Swap>> getUserById(Integer userId) {
        log.info("根据用户id获取用户信息");
        return Result.success(swapMapper.selectByUserId(userId));
    }

    @RequestMapping("/getDailyBatchSwapLest")
    public Result<Integer> getDailyBatchSwapLest(Integer userId) {
        log.info("获取用户剩余的批量换脸次数");
        return Result.success(userMapper.getDailyBatchSwapLeft(userId));
    }

    @RequestMapping("/getDailyGenImgLest")
    public Result<Integer> getDailyGenImgLest(Integer userId) {
        log.info("获取用户剩余的生成图片次数");
        return Result.success(userMapper.getDailyGenImgLeft(userId));
    }

    @RequestMapping("/getDailyFaceSwapLest")
    public Result<Integer> getDailyFaceSwapLest(Integer userId) {
        log.info("获取用户剩余的换脸次数");
        return Result.success(userMapper.getDailyFaceSwapLeft(userId));
    }

    @RequestMapping("/getDailyMultiFaceSwapLest")
    public Result<Integer> getDailyMultiFaceSwapLest(Integer userId) {
        log.info("获取用户多目标的批量换脸次数");
        return Result.success(userMapper.getDailyMultiFaceSwapLeft(userId));
    }

    @RequestMapping("/getDailyVideoSwapLest")
    public Result<Integer> getDailyVideoSwapLest(Integer userId) {
        log.info("获取用户剩余的视频换脸次数");
        return Result.success(userMapper.getDailyVideoSwapLeft(userId));
    }
}

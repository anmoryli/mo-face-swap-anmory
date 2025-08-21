package com.anmory.mofaceswap.model;

import lombok.Data;

import java.util.Date;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-19 下午10:32
 */

@Data
public class User {
    private Integer userId;
    private Integer dailyFaceSwapLeft;
    private Integer dailyVideoSwapLeft;
    private Integer dailyMultiSwapLeft;
    private Integer dailyBatchSwapLeft;
    private Integer dailyGenImgLeft;
    private Date createAt;
    private Date updateAt;
}

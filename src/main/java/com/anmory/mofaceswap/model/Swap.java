package com.anmory.mofaceswap.model;

import lombok.Data;

import java.util.Date;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-19 下午10:34
 */

@Data
public class Swap {
    private Integer swapId;
    private Integer userId;
    private String swapPath;
    private String type;
    private Date createAt;
    private Date updateAt;
}

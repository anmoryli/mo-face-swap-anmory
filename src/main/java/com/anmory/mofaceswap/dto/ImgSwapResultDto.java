package com.anmory.mofaceswap.dto;

import lombok.Data;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午6:00
 */

@Data
public class ImgSwapResultDto {
    private String srcUrl;
    private String dstUrl;
    private String srcFileName;
    private String dstFileName;
    private String swapRetUrl;
    private boolean isSrcFileDeleted;
    private boolean isDstFileDeleted;
    private Integer updateDailyFaceSwapLeft;
}

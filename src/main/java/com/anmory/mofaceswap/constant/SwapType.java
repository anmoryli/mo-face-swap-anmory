package com.anmory.mofaceswap.constant;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午6:34
 */

public enum SwapType {
    IMG_SWAP("imgSwap"),
    VIDEO_SWAP("videoSwap"),
    MULTI_SWAP("multiSwap"),
    BATCH_SWAP("batchSwap"),
    GEN_IMG("aiGenImg");
    private final String faceSwap;

    SwapType(String faceSwap) {
        this.faceSwap = faceSwap;
    }

    public String getFaceSwap() {
        return faceSwap;
    }
}

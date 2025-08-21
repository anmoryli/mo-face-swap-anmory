package com.anmory.mofaceswap.utils;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午6:26
 */

public class Version {
    public static String getVersion(String type) {
        if ("imgSwap".equals(type)) { // 用equals常量在前避免空指针
            return "a3c8d261fd14126eececf9812b52b40811e9ed557ccc5706452888cdeeebc0b6";
        } else if ("videoSwap".equals(type)) {
            return "537e83f7ed84751dc56aa80fb2391b07696c85a49967c72c64f002a0ca2bb224";
        } else if ("multiFace".equals(type)) {
            // TODO 多目标换脸待办
        } else if ("batchSwap".equals(type)) {
            // TODO 批量换脸待办
            return "a3c8d261fd14126eececf9812b52b40811e9ed557ccc5706452888cdeeebc0b6";
        }
        return null;
    }
}

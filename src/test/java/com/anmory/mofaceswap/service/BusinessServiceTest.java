package com.anmory.mofaceswap.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BusinessServiceTest {

    @Autowired
    private BusinessService businessService;
    List<String> targetImageUrls = List.of("" +
                    "https://anmory.com/mo-face-swap/msr.jpg",
            "https://anmory.com/mo-face-swap/lrx.jpg");
    @Test
    void performMultiFaceSwapWithValidation() throws Exception {
        String ret = businessService.performMultiFaceSwapWithValidation(1,
                "https://anmory.com/mo-face-swap/微信图片_20250811160556_93.jpg",
                targetImageUrls
                );
        System.out.println("ret: " + ret);
    }
}
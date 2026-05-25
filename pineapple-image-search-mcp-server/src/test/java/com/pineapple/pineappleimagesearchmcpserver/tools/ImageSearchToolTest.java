package com.pineapple.pineappleimagesearchmcpserver.tools;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ImageSearchToolTest {
    @Resource
    private ImageSearchTool imageSearchTool;

    @Test
    void testImageSearchTool() {
        String result = imageSearchTool.searchImage("basketball");
        Assertions.assertNotNull(result);
    }
}

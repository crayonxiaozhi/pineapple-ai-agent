package com.pineapple.pineappleaiagent.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class NBAAppDocumentLoaderTest {

    @Resource
    private NBAAppDocumentLoader nbaAppDocumentLoader;

    @Test
    void loadMarkdowns() {
        nbaAppDocumentLoader.loadMarkdowns();
    }
}
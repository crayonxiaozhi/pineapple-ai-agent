package com.pineapple.pineappleaiagent.agent.model;

import jakarta.annotation.Resource;
import org.checkerframework.checker.units.qual.A;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PineappleManusTest {

    @Resource
    private PineappleManus pineappleManus;

    @Test
    public void run() {
        String userPrompt = """
                我是一名CBA的赛事粉丝，我想去现场观赛，请帮我找到北京队主场 5 公里内的酒店，
                并结合一些网络图片，制定一份从中国安徽省去到北京队主场观赛并入住附近酒店的详细出行流程，
                并将其以 PDF 格式输出""";
        String answer = pineappleManus.run(userPrompt);
        Assertions.assertNotNull(answer);
    }
}
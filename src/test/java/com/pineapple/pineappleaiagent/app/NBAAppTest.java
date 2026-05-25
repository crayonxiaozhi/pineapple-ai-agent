package com.pineapple.pineappleaiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class NBAAppTest {
    @Resource
    private NBAApp nbaApp;

    @Test
    void testChat() {
        String chatId = UUID.randomUUID().toString();
        //第一轮
        String message ="你好，我是程序员小智";
        String answer = nbaApp.doChat(message,chatId);
        //第二轮
        message ="我喜欢洛杉矶湖人队，你觉得本赛季有机会拿总冠军吗";
        answer = nbaApp.doChat(message,chatId);
        Assertions.assertNotNull(answer);
        //第三轮
        message ="我喜欢什么球队？刚刚跟你说过，帮我回忆一下";
        answer = nbaApp.doChat(message,chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        String message ="你好，我是程序员小智,我想了解2026赛季洛杉矶湖人队的夺冠可能性，请为我分析";
        NBAApp.NBAReport nbaReport = nbaApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(nbaReport);
    }

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        String message ="我想了解一些NBA现役的超级球星，并且对其获得成就和历史地位比较感兴趣";
        String answer = nbaApp.doChatWithRag(message,chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithTools() {
        // 测试联网搜索：查询NBA最新动态
        testMessage("2025-2026赛季NBA总冠军最有可能是哪支球队？");

        // 测试网页抓取：获取NBA官网的球员数据
        testMessage("查看NBA中国官网（china.nba.cn）上勒布朗·詹姆斯的最新数据统计");

        // 测试资源下载：下载NBA相关图片
        testMessage("下载一张适合做手机壁纸的NBA球星高清图片为文件");

        // 测试终端操作：执行代码生成数据分析报告
        testMessage("执行Python3脚本，分析2025-2026赛季NBA球员场均得分并生成可视化报告");

        // 测试文件操作：保存用户数据
        testMessage("保存我关注的NBA球星档案到文件");

        // 测试PDF生成：生成NBA赛事分析报告
        testMessage("生成一份2025-2026赛季NBA季后赛对阵预测PDF，包含赛程分析和球队胜率预测");
    }

    private void testMessage(String message) {
        String chatId = UUID.randomUUID().toString();
        String answer = nbaApp.doChatWithTools(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithMcp() {
        String chatId = UUID.randomUUID().toString();
//        //测试地图 MCP
//        String message ="请为我推荐中央财经大学沙河校区附近的室内或者室外篮球场打篮球，直接为我推荐地点即可";
//        String answer = nbaApp.doChatWithMcp(message, chatId);
//        Assertions.assertNotNull(answer);
        //测试图片搜索 MCP
        String message ="帮我搜索一些NBA相关的图片";
        String answer = nbaApp.doChatWithMcp(message, chatId);
        Assertions.assertNotNull(answer);
    }
}
package com.pineapple.pineappleaiagent.demo.invoke;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
/**
 * HTTP 方式调用AI
 */
public class HTTPAiInvoke {

    public static void main(String[] args) {
        // 你的 API Key
        String apiKey = TestApiKey.API_KEY;

        // 请求地址
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

        // 构建请求体（和你的 curl 一模一样）
        JSONObject body = JSONUtil.createObj()
                .set("model", "qwen-plus")
                .set("input", JSONUtil.createObj()
                        .set("messages", JSONUtil.createArray()
                                .put(JSONUtil.createObj().set("role", "system").set("content", "You are a helpful assistant."))
                                .put(JSONUtil.createObj().set("role", "user").set("content", "你是谁？"))
                        )
                )
                .set("parameters", JSONUtil.createObj().set("result_format", "message"));

        // ==================== Hutool 一行发送请求 ====================
        String result = HttpUtil.createPost(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body.toString())
                .execute()
                .body();

        // 输出结果
        System.out.println("AI 返回：" + result);
    }
}
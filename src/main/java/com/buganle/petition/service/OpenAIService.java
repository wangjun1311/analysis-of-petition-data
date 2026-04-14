package com.buganle.petition.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.buganle.petition.config.LlmProperties;
import okhttp3.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Author:WJ
 * Date:2026/3/13 10:25
 * Description:<>
 */
@Service
public class OpenAIService {

    @Resource
    private LlmProperties llmProperties;

    private final OkHttpClient client;

    public OpenAIService(LlmProperties llmProperties) {
        // 初始化OKHttp客户端
        this.client = new OkHttpClient.Builder()
                .connectTimeout(llmProperties.getTimeout(), java.util.concurrent.TimeUnit.MILLISECONDS)
                .readTimeout(llmProperties.getTimeout(), java.util.concurrent.TimeUnit.MILLISECONDS)
                .writeTimeout(llmProperties.getTimeout(), java.util.concurrent.TimeUnit.MILLISECONDS)
                .build();
    }

    public String call(String prompt) {

        // 2. 构建请求参数
        Map<String, Object> requestBodyMap = new HashMap<>();
        requestBodyMap.put("model", llmProperties.getModel());

        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        messages.add(message);

        requestBodyMap.put("messages", messages);
        requestBodyMap.put("temperature", 0.3); // 降低随机性

        // 3. 创建 RequestBody
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
        RequestBody requestBody = RequestBody.create(
                JSON.toJSONString(requestBodyMap), // 内容字符串
                mediaType                          // 媒体类型
        );

        // 4. 构建完整请求
        Request request = new Request.Builder()
                .url(llmProperties.getUrl())
//                .addHeader("Authorization", "Bearer " + llmProperties.getKey())
                .addHeader("Content-Type", "application/json")
                .post(requestBody) // 直接传入构建好的 RequestBody
                .build(); // 这里的 build() 是 Request.Builder 的，没问题

        // 5. 执行请求并解析结果
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new Exception("大模型调用失败，状态码：" + response.code() + "，信息：" + response.message());
            }
            String responseBody = response.body().string();
            // 解析大模型返回的核心内容
            JSONObject jsonObject = JSON.parseObject(responseBody);
            return jsonObject.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("调用大模型服务异常: " + e.getMessage(), e);
        }
    }


}

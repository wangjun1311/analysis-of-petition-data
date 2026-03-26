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

    /**
     * 调用大模型解析信访内容
     *
     * @param content 信访详细内容
     * @return 大模型返回的JSON字符串
     * @throws Exception 调用异常
     */
    public String analyzePetitionContent(String content) throws Exception {
        // 1. 构建大模型提示词（明确返回JSON格式）
        // String prompt = String.format("请分析以下信访内容，提取其中的时间、地点、投诉问题，严格按照以下JSON格式返回，不要添加任何额外内容：\n" +
        //         "{\n" +
        //         "  \"time\": \"提取的时间（如无则为null）\",\n" +
        //         "  \"location\": \"提取的地点（如无则为null）\",\n" +
        //         "  \"problem\": \"提取的投诉问题（简要总结）\"\n" +
        //         "}\n" +
        //         "信访内容：%s", content);
//        String prompt = buildPrompt(content);

        String prompt = "请介绍一下你自己";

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
        }
    }

    /**
     * 构建提示词（包含任务描述、分类体系、示例）
     */
    private String buildPrompt(String content) {
        String prompt =
                "你是一名信访数据分析专家。请从以下信访内容中提取关键信息，并以JSON格式返回。\n\n" +
                        "任务要求：\n" +
                        "- 问题大类（一级分类）：从以下选项中选择一个：事故处理类、执法规范类、违章处罚类、设施管理类、业务办理类、队伍作风类、其他。\n" +
                        "- 具体事由（二级分类）：在一级分类下提炼最匹配的简短事由，必须与一级分类的定性一致。\n" +
                        "- 涉及对象：被投诉或事件中的主体，如“路面交警”、“辅警”、“电子警察”等；若无则输出空字符串。\n" +
                        "- 诉求类型：信访人明确提出的要求，如“撤销处罚”、“重新认定事故责任”等；若无法明确则输出空字符串。\n\n" +
                        "一级分类及二级分类参考：\n" +
                        "- 事故处理类：责任认定不服、复核维持不满、未出具认定书、肇事逃逸未处理、顶包、事故证明缺失、鉴定异议\n" +
                        "- 执法规范类：态度恶劣、一人执法、辅警单独执法、未出示证件、未佩戴执法记录仪、选择性执法、暴力执法、违规扣车\n" +
                        "- 违章处罚类：违停异议、电子眼误拍、未提醒直接罚、逐利执法、处罚过重、错误适用法条\n" +
                        "- 设施管理类：信号灯故障、标线不清、监控缺失、设备故障、设施不合理\n" +
                        "- 业务办理类：吊销驾照不服、过户问题、年检异议、考试名额、12123系统问题\n" +
                        "- 队伍作风类：受贿、包庇、吃拿卡要、办人情案、充当保护伞\n" +
                        "- 其他：建议咨询、非公安事项、表扬信等\n\n" +
                        "涉及对象参考：路面交警、事故民警、窗口民警、辅警、电子警察、测速仪、信号灯、鉴定机构、停车场、拖车公司、肇事者、对方司机等。\n\n" +
                        "诉求类型参考：撤销处罚、撤销记分、重新认定事故责任、追责民警、赔偿损失、出具文书、追查逃逸者、返还车辆、恢复驾照等。\n\n" +
                        "注意：\n" +
                        "- 二级分类可以是上表未列出的合理事由，但必须与一级分类一致。\n" +
                        "- 输出必须是一个严格的 JSON 对象，不要包含任何其他文字。\n" +
                        "- 若某字段无对应信息，输出空字符串 \"\"。\n\n" +
                        "信访内容：" + content + "\n\n" +
                        "请返回JSON：\n" +
                        "{\n" +
                        "  \"问题大类\": \"\",\n" +
                        "  \"具体事由\": \"\",\n" +
                        "  \"涉及对象\": \"\",\n" +
                        "  \"诉求类型\": \"\"\n" +
                        "}\n";
        return prompt;
    }

}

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
        String prompt = getPrompt(content);

        // String prompt = "请介绍一下你自己";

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

    public static String getPrompt(String petitionContent) {
        String prompt =
                "你是一名信访数据分析专家，请根据以下分类标准对信访内容进行智能分类。\n\n" +
                        "【分类标准】\n" +
                        "一、信访主体：\n" +
                        "汽车驾驶人、货车驾驶人、校车驾驶人、摩托车驾驶人、电动自行车驾驶人、行人、驾照学习者、公司企业工作人员、交警、辅警、交警家属、其他\n\n" +
                        "二、群众诉求（可选多个）：\n" +
                        "- 申诉求决类：不服具体处理决定、要求履行法定职责、要求国家赔偿、解决矛盾纠纷\n" +
                        "- 建议意见类：交通组织优化类、设施建设完善类、执法管理策略类、服务流程创新类\n" +
                        "- 检举控告类：执法执勤违规类、窗口与业务腐败类、事故处理失职渎职类\n\n" +
                        "三、信访焦点（可选多个）：\n" +
                        "- 道路交通事故处理：事故责任认定异议、事故赔偿不到位、办案效率低态度不当\n" +
                        "- 道路交通执勤执法：辅警单独执法、未出具书面凭证、未告知权利义务、执法记录仪使用不规范、扣押车辆、选择性执法、乱罚款滥收费、执法态度恶劣\n" +
                        "- 机动车和驾驶人管理：机动车业务、驾驶证业务、驾驶人管理、非机动车业务\n" +
                        "- 公安交通管理信息服务：交通信号灯、标志标线、监控设备、12123APP、交通秩序管理\n" +
                        "- 违法违纪类：收受贿赂、徇私枉法、滥用职权、玩忽职守、泄露执法信息\n" +
                        "- 内部组织人事：选拔任用、招录辞退、编制职位、工资待遇、离休、优待抚恤\n" +
                        "- 其他类投诉：举报其他违法行为、不按合同约定履行、涉警民事纠纷、恶意举报诬告陷害交警、已审结案件\n\n" +
                        "【信访内容】\n" +
                        "%s\n\n" +
                        "【输出要求】\n" +
                        "1. 必须返回标准JSON格式\n" +
                        "2. 如果某维度无法判断，返回其他或空数组\n" +
                        "3. 同一维度可包含多个分类，用数组表示\n" +
                        "4. 给出判断依据\n\n" +
                        "【输出格式】\n" +
                        "{\n" +
                        " subject: 主体类型,\n" +
                        " appeal_l1: 群众诉求大类,\n" +
                        " appeal_l2: 群众诉求小类,\n" +
                        " focus_l1: 信访焦点大类,\n" +
                        " focus_l2: 信访焦点小类,\n" +
                        " comment: 判断依据\n" +
                        "}";
        return String.format(prompt, petitionContent);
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

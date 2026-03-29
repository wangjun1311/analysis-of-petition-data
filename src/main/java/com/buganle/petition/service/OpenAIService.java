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
        String prompt = getPrompt1(content);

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
        requestBodyMap.put("reasoning_effort", "medium");
        requestBodyMap.put("temperature", 0.1); // 降低随机性

        // 3. 创建 RequestBody
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
        RequestBody requestBody = RequestBody.create(
                JSON.toJSONString(requestBodyMap), // 内容字符串
                mediaType                          // 媒体类型
        );

        // 4. 构建完整请求
        Request request = new Request.Builder()
                .url(llmProperties.getUrl())
                .addHeader("Authorization", "Bearer " + llmProperties.getKey())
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
                        "汽车驾驶人、货车驾驶人、校车驾驶人、摩托车驾驶人、电动自行车驾驶人、行人、驾照学习者、公司企业人员、交警、辅警、其他\n\n" +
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
                        "1. 必须返回标准JSON格式,严禁使用Markdown格式（如果包含 ```json 或 ``` 标记，则删除这些标记，只返回{}中的内容）\n" +
                        "2. 如果某维度无法判断，返回其他或空数组\n" +
                        "3. 同一维度可包含多个分类，用分号隔开\n" +
                        "4. 给出判断依据\n\n" +
                        "请返回JSON格式：\n" +
                        "{subject: 主体类型, appeal_l1: 群众诉求大类, appeal_l2: 群众诉求小类, focus_l1: 信访焦点大类, focus_l2: 信访焦点小类, comment: 判断依据}";
        return String.format(prompt, petitionContent);
    }

    private static final String PROMPT_HEADER =
            "你是一名信访数据分析专家，请根据以下分类标准对信访内容进行智能分类。\n\n" +
                    "【重要区分】\n" +
                    "- 群众诉求 = 群众想要什么（目的/期望），关注\"动词\"：要求、建议、举报\n" +
                    "- 信访焦点 = 问题出在哪里（业务领域），关注\"名词\"：事故、执法、车管\n\n" +
                    "【分类标准】\n\n";

    private static final String PROMPT_SUBJECT =
            "## 一、信访主体（12类）\n" +
                    "| 主体类型 | 情形关键词 |\n" +
                    "|----------|------------|\n" +
                    "| 汽车驾驶人 | 持有汽车驾驶证、驾驶小型汽车、驾驶大型汽车、开轿车 |\n" +
                    "| 货车驾驶人 | 驾驶货运车辆、从事货物运输、开货车、卡车司机 |\n" +
                    "| 校车驾驶人 | 驾驶校车、接送学生、幼儿园校车 |\n" +
                    "| 摩托车驾驶人 | 驾驶两轮摩托车、驾驶三轮摩托车、摩的 |\n" +
                    "| 电动自行车驾驶人 | 驾驶电动自行车、电瓶车、电动车 |\n" +
                    "| 行人 | 步行通行、过马路、走路、人行横道 |\n" +
                    "| 驾照学习者 | 正在学车、考驾照、驾校学员、练车 |\n" +
                    "| 公司企业工作人员 | 代表公司反映、涉及企业车辆、单位车辆 |\n" +
                    "| 交警 | 交警身份人员、我是交警 |\n" +
                    "| 辅警 | 辅警身份人员、我是辅警 |\n" +
                    "| 交警家属 | 交警亲属、家人是交警 |\n" +
                    "| 其他 | 无法归入上述类别 |\n\n";

    private static final String PROMPT_DEMAND_HEADER =
            "## 二、群众诉求（3大类11小类）\n\n" +
                    "### 申诉求决类（要求政府解决问题）\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 不服具体处理决定 | 不服、撤销、复议、认定不公、处罚不当、异议 |\n" +
                    "| 要求履行法定职责 | 要求查处、要求处理、要求履职、为什么不管、请处理 |\n" +
                    "| 要求国家赔偿 | 赔偿、补偿、损失承担、国家赔偿、经济损失 |\n" +
                    "| 解决矛盾纠纷 | 调解、协调、化解、争议、双方纠纷、矛盾 |\n\n" +
                    "### 建议意见类（提出改进建议）\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 交通组织优化类 | 建议调整、优化、信号灯、路口、单行、限行、交通组织 |\n" +
                    "| 设施建设完善类 | 增设、修建、护栏、标志、标线、路灯、设施、完善 |\n" +
                    "| 执法管理策略类 | 加强管理、调整方式、增加警力、整治、规范、管理策略 |\n" +
                    "| 服务流程创新类 | 优化流程、增加窗口、网上办理、便民、简化、服务 |\n\n" +
                    "### 检举控告类（举报违规行为）\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 执法执勤违规类 | 举报违规、程序违法、不当执法、违规操作、执法问题 |\n" +
                    "| 窗口与业务腐败类 | 收钱、吃拿卡要、好处费、走后门、腐败、受贿 |\n" +
                    "| 事故处理失职渎职类 | 偏袒、不公、人情、渎职、包庇、失职、事故处理 |\n\n";

    private static final String PROMPT_FOCUS_PART1 =
            "## 三、信访焦点（7大类25小类）\n\n" +
                    "### 道路交通事故处理\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 事故责任认定异议 | 责任划分、认定不服、主次责、责任争议、事故认定 |\n" +
                    "| 事故赔偿不到位 | 赔偿金额、赔付、执行、赔偿争议、赔偿少 |\n" +
                    "| 办案效率低态度不当 | 处理慢、拖延、效率低、态度差、时间长 |\n\n" +
                    "### 道路交通执勤执法\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 辅警单独执法 | 辅警开单、辅警独立、辅警执法、辅警处罚 |\n" +
                    "| 未出具书面凭证 | 没给决定书、无凭证、没收据、未出具 |\n" +
                    "| 未告知权利义务 | 未告知、没说权利、未说明依据、未告知申诉 |\n" +
                    "| 执法记录仪使用不规范 | 没开记录仪、无录像、记录仪问题、未开启 |\n" +
                    "| 扣押车辆 | 扣车、车辆被扣、扣押争议、拖车 |\n" +
                    "| 选择性执法 | 只罚我、不公平、针对性、区别对待、选择性 |\n" +
                    "| 乱罚款滥收费 | 罚款过高、乱收费、收费不合理、罚款多 |\n" +
                    "| 执法态度恶劣 | 态度差、言语不当、辱骂、恶劣、态度不好 |\n\n";

    private static final String PROMPT_FOCUS_PART2 =
            "### 机动车和驾驶人管理\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 机动车业务 | 上牌、年检、过户、登记、车辆业务 |\n" +
                    "| 驾驶证业务 | 考驾照、换证、补证、吊销、驾驶证 |\n" +
                    "| 驾驶人管理 | 记分、审验、学习、满分教育、驾驶人 |\n" +
                    "| 非机动车业务 | 电动车上牌、自行车、非机动车 |\n\n" +
                    "### 公安交通管理信息服务\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 交通信号灯 | 红绿灯、信号时长、配时、信号灯 |\n" +
                    "| 标志标线 | 标志不清、标线、指示牌、标识 |\n" +
                    "| 监控设备 | 摄像头、电子眼、监控、抓拍 |\n" +
                    "| 12123APP | APP、网上办理、系统、平台 |\n" +
                    "| 交通秩序管理 | 拥堵、停车、占道、秩序、乱停 |\n\n";

    private static final String PROMPT_FOCUS_PART3 =
            "### 违法违纪类\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 收受贿赂 | 收钱、受贿、贿赂、好处费 |\n" +
                    "| 徇私枉法 | 偏袒、徇私、枉法、不公正、人情 |\n" +
                    "| 滥用职权 | 越权、滥用权力、超越职权 |\n" +
                    "| 玩忽职守 | 不作为、失职、疏忽、不履职 |\n" +
                    "| 泄露执法信息 | 泄露、隐私、信息外泄 |\n\n" +
                    "### 内部组织人事\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 选拔任用 | 提拔、任用、晋升、干部 |\n" +
                    "| 招录辞退 | 招聘、录用、辞退、开除 |\n" +
                    "| 编制职位 | 编制、岗位、职位 |\n" +
                    "| 工资待遇 | 工资、福利、待遇、薪酬 |\n" +
                    "| 离休 | 退休、离休、养老 |\n" +
                    "| 优待抚恤 | 抚恤、优待、工伤、补助金 |\n\n" +
                    "### 其他类投诉\n" +
                    "| 小类 | 情形关键词 |\n" +
                    "|------|------------|\n" +
                    "| 举报其他违法行为 | 举报违法、其他违规 |\n" +
                    "| 不按合同约定履行 | 合同、约定、未履行 |\n" +
                    "| 涉警民事纠纷 | 民事纠纷、涉警争议 |\n" +
                    "| 恶意举报诬告陷害交警 | 诬告、陷害、恶意举报 |\n" +
                    "| 已审结案件 | 已结案、已判决、重复信访 |\n\n";

    private static final String PROMPT_FOOTER =
            "【信访内容】\n" +
                    "%s\n\n" +
                    "【分析步骤】\n" +
                    "1. 先判断信访主体是谁（从内容中推断）\n" +
                    "2. 再分析群众想要什么（诉求=目的/期望）\n" +
                    "3. 最后确定问题出在哪个业务领域（焦点=领域/事项）\n\n" +
                    "【输出要求】\n" +
                    "1. 必须返回标准JSON格式，不要有任何额外说明\n" +
                    "2. 每个分类需说明匹配了哪些关键词\n" +
                    "3. 同一维度可包含多个分类，用分号隔开\n" +
                    "4. 给出分类置信度（0-1之间的小数）\n" +
                    "5. 如无法判断，返回\"其他\"或空字符串\n\n" +
                    "【输出格式】\n" +
                    "{\n" +
                    "  \"subject\": " +
                    "    {\"type\": \"主体类型\", \"matched_keywords\": [\"关键词1\", \"关键词2\"], \"confidence\": 0.95, \"reason\": \"判断依据\"},\n" +
                    "  \"demand\": " +
                    "    {\"category\": \"大类\", \"subcategory\": \"小类\", \"matched_keywords\": [\"关键词\"], \"confidence\": 0.90, \"reason\": \"判断依据\"},\n" +
                    "  \"focus\": " +
                    "    {\"category\": \"大类\", \"subcategory\": \"小类\", \"matched_keywords\": [\"关键词\"], \"confidence\": 0.85, \"reason\": \"判断依据\"},\n" +
                    "  \"summary\": \"内容摘要\"\n" +
                    "}";

    /**
     * 获取完整的Prompt字符串
     *
     * @param petitionContent 信访内容
     * @return 完整的Prompt字符串
     */
    public static String getPrompt1(String petitionContent) {
        String prompt = PROMPT_HEADER +
                PROMPT_SUBJECT +
                PROMPT_DEMAND_HEADER +
                PROMPT_FOCUS_PART1 +
                PROMPT_FOCUS_PART2 +
                PROMPT_FOCUS_PART3 +
                String.format(PROMPT_FOOTER, petitionContent);
        return prompt;
    }


}

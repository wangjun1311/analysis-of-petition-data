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
        String prompt = buildPrompt(content);

//         String prompt = "请介绍一下你自己";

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

    private String buildPrompt(String rawContent) {
        String identityEnum = "汽车驾驶人,货车驾驶人,校车驾驶人,摩托车驾驶人,电动自行车驾驶人,行人,驾照学习者,公司企业工作人员,交警,辅警,交警家属,其他";
        String appealThreeLevels = this.getAppealThreeLevels();
        String focusThreeLevels = this.getFocusThreeLevels();

        return "你是一个信访内容智能分类专家。请根据给定的分类体系，分析以下信访内容，输出JSON格式的结果。\n\n" +
                "【分类体系】\n" +
                "一、信访人员身份（单选）：\n" +
                "[" + identityEnum + "]\n\n" +
                "二、群众诉求（可多选，三层结构）：\n" +
                "详细分类如下：\n" +
                appealThreeLevels + "\n\n" +
                "三、信访焦点（可多选，三层结构）：\n" +
                "详细分类如下：\n" +
                focusThreeLevels + "\n\n" +
                "【输入信访内容】：\n" +
                rawContent + "\n\n" +
                "【输出要求】：\n" +
                "1. **重要：只输出纯JSON对象，不要包含任何代码块标记（如```json或```），不要有任何额外的解释、注释或文本。输出必须以 { 开头，以 } 结束。**\n" +
                "2. identity字段：字符串，从身份枚举中选择一个最匹配的，无法确定填\"其他\"。\n" +
                "3. appeal_level1字段：数组，元素从\"申诉求决类,建议意见类,检举控告类\"中选择（可多个）。\n" +
                "4. appeal_level2字段：数组，元素从对应的二级子类中选择（与appeal_level1对应）。\n" +
                "5. appeal_level3字段：数组，元素从对应的三级具体诉求中选择（与appeal_level2对应）。\n" +
                "6. focus_level1字段：数组，元素从焦点一级类别中选择。\n" +
                "7. focus_level2字段：数组，元素从焦点二级类别中选择（与focus_level1对应）。\n" +
                "8. focus_level3字段：数组，元素从焦点三级具体描述中选择（与focus_level2对应）。\n" +
                "9. confidence字段：浮点数0-1，表示整体置信度。\n" +
                "10. 如果某个字段无法确定，对应数组可留空[]。\n\n" +
                "示例输出格式：\n" +
                "{\n" +
                "  \"identity\": \"汽车驾驶人\",\n" +
                "  \"appeal_level1\": [\"申诉求决类\", \"检举控告类\"],\n" +
                "  \"appeal_level2\": [\"不服具体处理决定\", \"执法执勤违规类\"],\n" +
                "  \"appeal_level3\": [\"对交通事故责任认定不服\", \"选择性执法\"],\n" +
                "  \"focus_level1\": [\"道路交通事故处理\", \"道路交通执勤执法\"],\n" +
                "  \"focus_level2\": [\"事故责任认定异议\", \"辅警单独执法\"],\n" +
                "  \"focus_level3\": [\"事故责任认定不公\", \"辅警单独开具罚单\"],\n" +
                "  \"confidence\": 0.92\n" +
                "}";
    }

    private String buildIdentityPrompt(String rawContent) {
        String identityEnum = "汽车驾驶人,货车驾驶人,校车驾驶人,摩托车驾驶人,电动自行车驾驶人,行人,驾照学习者,公司企业工作人员,交警,辅警,交警家属,其他";

        return "你是一个信访内容智能分类专家。请根据给定的分类体系，分析以下信访内容，输出JSON格式的结果。\n\n" +
                "【分类体系】\n" +
                "信访人员身份（单选）：\n" +
                "[" + identityEnum + "]\n\n" +
                "【输入信访内容】：\n" +
                rawContent + "\n\n" +
                "【输出要求】：\n" +
                "1. **重要：只输出纯JSON对象，不要包含任何代码块标记（如```json或```），不要有任何额外的解释、注释或文本。输出必须以 { 开头，以 } 结束。**\n" +
                "2. identity字段：字符串，从身份枚举中选择一个最匹配的，无法确定填\"其他\"。\n" +
                "3. confidence字段：浮点数0-1，表示整体置信度。\n" +
                "示例输出格式：\n" +
                "{\n" +
                "  \"identity\": \"汽车驾驶人\",\n" +
                "  \"confidence\": 0.92\n" +
                "}";
    }

    /**
     * 生成三级焦点详情（直接拼接）
     */
    private String getAppealThreeLevels() {
        // 群众诉求三层分类详细说明
        return          "（一）、申诉求决类\n" +
                        "  1. 不服具体处理决定\n" +
                        "     - 对交通事故责任认定不服\n" +
                        "     - 对行政处罚决定不服（警告/罚款/扣分/吊销驾照）\n" +
                        "     - 对强制措施不服（扣车/扣证）\n" +
                        "     - 对不予立案决定不服\n" +
                        "  2. 要求履行法定职责\n" +
                        "     - 要求查处违法行为\n" +
                        "     - 要求追查肇事逃逸\n" +
                        "     - 要求保护权益（人身/财产）\n" +
                        "  3. 要求国家赔偿\n" +
                        "     - 行政赔偿（违法扣车/错误处罚导致车辆损坏或停运损失）\n" +
                        "     - 刑事赔偿（错误刑事立案导致被错误羁押）\n" +
                        "  4. 解决矛盾纠纷\n" +
                        "     - 事故损害赔偿调解\n" +
                        "     - 涉警民事纠纷\n" +
                        "（二）、建议意见类\n" +
                        "  1. 交通组织优化类\n" +
                        "     - 信号灯配时优化\n" +
                        "     - 道路渠化改造\n" +
                        "     - 拥堵治理建议\n" +
                        "  2. 设施建设完善类\n" +
                        "     - 标志标线设置/完善\n" +
                        "     - 电子监控增设\n" +
                        "     - 停车管理改进\n" +
                        "  3. 执法管理策略类\n" +
                        "     - 专项整治建议\n" +
                        "     - 执法方式改进建议\n" +
                        "  4. 服务流程创新类\n" +
                        "     - 窗口服务增设绿色通道\n" +
                        "     - 简化异地换证流程\n" +
                        "     - 新媒体发布实时路况\n" +
                        "     - 加强农村交通安全宣传\n" +
                        "（三）、检举控告类\n" +
                        "  1. 执法执勤违规类\n" +
                        "     - 下达罚没指标\n" +
                        "     - 乱罚款\n" +
                        "     - 违规设置电子监控\n" +
                        "     - 随意拦车扣车\n" +
                        "     - 选择性执法\n" +
                        "     - 滥用自由裁量权\n" +
                        "     - 态度冷硬横推\n" +
                        "     - 暴力执法\n" +
                        "     - 不出示证件\n" +
                        "     - 不佩戴执法记录仪\n" +
                        "     - 违法扣留车辆牌证\n" +
                        "  2. 窗口与业务腐败类\n" +
                        "     - 与非法中介内外勾结\n" +
                        "     - 违规办理牌证/考试/消分\n" +
                        "     - 收受财物/接受宴请/办人情案/关系案/金钱案\n" +
                        "     - 降低考试标准\n" +
                        "     - 为非法改装车“开绿灯”\n" +
                        "     - 违规收费\n" +
                        "  3. 事故处理失职渎职类\n" +
                        "     - 接警后无故不出警\n" +
                        "     - 逃逸案件侦办不力\n" +
                        "     - 出具虚假认定书\n" +
                        "     - 帮助骗保\n" +
                        "     - 违规指定鉴定机构\n" +
                        "     - 超期扣车\n" +
                        "     - 超期认定\n" +
                        "     - 违规收取事故车辆费用\n" +
                        "     - 程序不当\n" +
                        "     - 违规处理违法";
    }

    /**
     * 生成完整的信访焦点三层分类详情（与群众诉求格式保持一致）
     */
    private String getFocusThreeLevels() {
        return          "（一）、道路交通事故处理\n" +
                        "  1. 事故责任认定异议\n" +
                        "     - 事故责任认定不公\n" +
                        "     - 责任认定偏袒一方\n" +
                        "     - 认定依据不充分\n" +
                        "     - 未考虑全部证据\n" +
                        "     - 事实不清\n" +
                        "     - 认定程序不规范\n" +
                        "  2. 事故赔偿不到位\n" +
                        "     - 肇事车辆无保险或保险赔偿不够\n" +
                        "     - 救助基金申请困难\n" +
                        "     - 赔偿调解不成功\n" +
                        "  3. 办案效率低/态度不当\n" +
                        "     - 肇事者逃逸未抓获\n" +
                        "     - 逃逸案件侦破不力\n" +
                        "     - 案件处理周期长\n" +
                        "     - 鉴定结论出具慢\n" +
                        "     - 调解工作不及时\n" +
                        "     - 对当事人咨询置之不理、态度冷漠\n" +
                        "（二）、道路交通执勤执法\n" +
                        "  1. 辅警单独执法\n" +
                        "     - 辅警单独开具罚单\n" +
                        "     - 辅警单独进行酒驾检查\n" +
                        "     - 辅警单独扣留车辆\n" +
                        "  2. 未出具书面凭证\n" +
                        "     - 扣押车辆未出具行政强制措施凭证\n" +
                        "     - 处罚决定书填写不规范\n" +
                        "     - 未当场交付书面凭证\n" +
                        "     - 凭证事后补开\n" +
                        "  3. 未告知权利义务\n" +
                        "     - 未告知可以申请行政复议\n" +
                        "     - 未告知可以提起行政诉讼\n" +
                        "     - 未告知扣押期限和取回程序\n" +
                        "     - 未告知处罚的事实、理由和依据\n" +
                        "  4. 执法记录仪使用不规范\n" +
                        "     - 执法时未开启执法记录仪\n" +
                        "     - 执法记录仪视频缺失\n" +
                        "     - 拒绝提供执法记录仪视频\n" +
                        "     - 执法记录仪视频与事实不符\n" +
                        "  5. 扣押车辆\n" +
                        "     - 车辆被扣押超期未处理\n" +
                        "     - 延长扣押未告知理由\n" +
                        "     - 检验鉴定超期\n" +
                        "     - 公告期满后未及时处置\n" +
                        "     - 车辆财物扣押期间保管不善\n" +
                        "  6. 选择性执法\n" +
                        "     - 同一路段有的处罚有的不处罚\n" +
                        "     - 对本地车辆和外地车辆区别对待\n" +
                        "     - 对普通车辆和特权车辆区别对待\n" +
                        "  7. 乱罚款、滥收费\n" +
                        "     - 罚款金额与违法程度不匹配\n" +
                        "     - 罚款不开票据\n" +
                        "     - 违规收取停车费\n" +
                        "     - 罚款标准不公开透明\n" +
                        "  8. 执法态度恶劣\n" +
                        "     - 态度冷漠、言语生硬\n" +
                        "     - 拒绝解答群众疑问\n" +
                        "     - 挂断群众电话\n" +
                        "     - 威胁恐吓当事人\n" +
                        "     - 对当事人使用暴力\n" +
                        "（三）、机动车和驾驶人管理\n" +
                        "  1. 机动车业务\n" +
                        "     - 机动车号牌申请/注册登记/抵押登记/过户登记\n" +
                        "     - 车辆改装\n" +
                        "     - 车辆交强险/车辆年检/车辆报废处理\n" +
                        "  2. 驾驶证业务\n" +
                        "     - 驾驶证办理/补办\n" +
                        "     - 考试安排/考试组织/考场纪律\n" +
                        "  3. 驾驶人管理\n" +
                        "     - 驾驶人体检\n" +
                        "  4. 非机动车业务\n" +
                        "     - 非机动车挂牌/保险\n" +
                        "（四）、公安交通管理信息服务\n" +
                        "  1. 交通信号灯\n" +
                        "     - 信号灯配时不科学\n" +
                        "     - 信号灯故障或损坏\n" +
                        "     - 应设未设信号灯\n" +
                        "  2. 标志标线\n" +
                        "     - 标线模糊不清或缺失\n" +
                        "     - 标志标线设置不合理\n" +
                        "     - 应设未设标志标线\n" +
                        "     - 标志标线被遮挡或视线不良\n" +
                        "     - 标志标线之间或与其他设施不匹配\n" +
                        "  3. 监控设备\n" +
                        "     - 设备故障\n" +
                        "     - 违法抓拍异议\n" +
                        "     - 监控设备未向社会公布\n" +
                        "  4. 12123APP\n" +
                        "     - 重复缴纳罚款\n" +
                        "     - 客服与沟通渠道不畅\n" +
                        "  5. 交通秩序管理\n" +
                        "     - 交通管制政策/措施的咨询、投诉或建议\n" +
                        "     - 交通拥堵问题的投诉、举报或建议\n" +
                        "     - 交通安全问题的咨询、投诉或建议\n" +
                        "（五）、违法违纪类\n" +
                        "  1. 收受贿赂\n" +
                        "     - 收受当事人贿赂、礼品、礼金\n" +
                        "     - 向当事人索要财物\n" +
                        "  2. 徇私枉法\n" +
                        "     - 事故责任认定偏袒一方\n" +
                        "     - 酒驾醉驾处理不公\n" +
                        "     - 违法处理\"说情放行\"\n" +
                        "     - 刑事案件降格处理\n" +
                        "  3. 滥用职权\n" +
                        "     - 超越职权执法\n" +
                        "     - 违法扣留车辆\n" +
                        "     - 违法扣留证件\n" +
                        "  4. 玩忽职守\n" +
                        "     - 出警慢\n" +
                        "     - 拒绝出警\n" +
                        "     - 肇事逃逸案件不追查\n" +
                        "     - 未对嫌疑车辆驾驶人验酒\n" +
                        "     - 对群众反复举报的严重违法行为不查处\n" +
                        "     - 对熟人或关系户网开一面\n" +
                        "     - 只处罚不纠正\n" +
                        "  5. 泄露执法信息\n" +
                        "     - 泄露事故信息\n" +
                        "     - 泄露违法信息\n" +
                        "     - 与\"黄牛\"内外勾结泄露信息\n" +
                        "     - 泄露或贩卖车辆档案信息\n" +
                        "     - 泄露行驶轨迹等公民个人信息\n" +
                        "（六）、内部组织人事\n" +
                        "  1. 选拔任用\n" +
                        "     - 跑官要官\n" +
                        "     - 任人唯亲\n" +
                        "     - 干部任免\n" +
                        "     - 职务升降\n" +
                        "  2. 招录辞退\n" +
                        "     - 招聘录用\n" +
                        "     - 辞退\n" +
                        "  3. 编制职位\n" +
                        "     - 编制管理\n" +
                        "     - 职务管理\n" +
                        "  4. 工资待遇\n" +
                        "     - 提高辅警收入\n" +
                        "  5. 离休\n" +
                        "     - 离休待遇\n" +
                        "  6. 优待抚恤\n" +
                        "     - 评残及伤残抚恤\n" +
                        "     - 烈士抚恤\n" +
                        "（七）、其他类投诉\n" +
                        "  1. 其他投诉\n" +
                        "     - 举报其他违法行为\n" +
                        "     - 不按合同约定履行\n" +
                        "     - 涉警民事纠纷\n" +
                        "     - 恶意举报、诬告陷害交警\n" +
                        "     - 法院、检察院、行政复议机关、仲裁机关已审结案件\n";
    }
    /**
     * 生成三级焦点详情（直接拼接）
     */
    private String getFocusLevel2And3Detail() {
        return "- 道路交通事故处理：\n" +
                "  * 事故责任认定异议：事故责任认定不公,责任认定偏袒一方,认定依据不充分,未考虑全部证据,事实不清,认定程序不规范\n" +
                "  * 事故赔偿不到位：肇事车辆无保险或保险赔偿不够,救助基金申请困难,赔偿调解不成功\n" +
                "  * 办案效率低/态度不当：肇事者逃逸未抓获,逃逸案件侦破不力,案件处理周期长,鉴定结论出具慢,调解工作不及时,对当事人咨询置之不理、态度冷漠\n" +
                "- 道路交通执勤执法：\n" +
                "  * 辅警单独执法：辅警单独开具罚单,辅警单独酒驾检查,辅警单独扣留车辆\n" +
                "  * 未出具书面凭证：扣押车辆未出具行政强制措施凭证,处罚决定书填写不规范,未当场交付书面凭证,凭证事后补开\n" +
                "  * 未告知权利义务：未告知可申请行政复议,未告知可提起行政诉讼,未告知扣押期限和取回程序,未告知处罚的事实理由依据\n" +
                "  * 执法记录仪使用不规范：执法时未开启记录仪,视频缺失,拒绝提供视频,视频与事实不符\n" +
                "  * 扣押车辆：超期未处理,延长扣押未告知理由,检验鉴定超期,公告期满未处置,保管不善\n" +
                "  * 选择性执法：同路段处罚不一,本地外地车区别对待,普通车特权车区别对待\n" +
                "  * 乱罚款滥收费：罚款金额与违法程度不匹配,罚款不开票据,违规收取停车费,标准不透明\n" +
                "  * 执法态度恶劣：态度冷漠言语生硬,拒绝解答疑问,挂断电话,威胁恐吓,使用暴力\n" +
                "- 机动车和驾驶人管理：\n" +
                "  * 机动车业务：号牌申请/注册/抵押/过户,车辆改装,交强险/年检/报废\n" +
                "  * 驾驶证业务：办理/补办,考试安排/组织/纪律\n" +
                "  * 驾驶人管理：驾驶人体检\n" +
                "  * 非机动车业务：挂牌,保险\n" +
                "- 公安交通管理信息服务：\n" +
                "  * 交通信号灯：配时不科学,故障或损坏,应设未设\n" +
                "  * 标志标线：模糊不清或缺失,设置不合理,应设未设,被遮挡,与其他设施不匹配\n" +
                "  * 监控设备：设备故障,违法抓拍异议,未向社会公布\n" +
                "  * 12123APP：重复缴纳罚款,客服沟通不畅\n" +
                "  * 交通秩序管理：管制政策咨询/投诉,拥堵问题,交通安全问题\n" +
                "- 违法违纪类：\n" +
                "  * 收受贿赂：收受当事人贿赂/礼品/礼金,索要财物\n" +
                "  * 徇私枉法：责任认定偏袒,酒驾醉驾处理不公,说情放行,刑事案件降格处理\n" +
                "  * 滥用职权：超越职权执法,违法扣留车辆/证件\n" +
                "  * 玩忽职守：出警慢/拒绝出警,逃逸案件不追查,未验酒,对反复举报不查处,关系户网开一面,只处罚不纠正\n" +
                "  * 泄露执法信息：泄露事故/违法信息,与黄牛勾结,泄露车辆档案/行驶轨迹\n" +
                "- 内部组织人事：\n" +
                "  * 选拔任用：跑官要官,任人唯亲,干部任免,职务升降\n" +
                "  * 招录辞退：招聘录用,辞退\n" +
                "  * 编制职位：编制管理,职务管理\n" +
                "  * 工资待遇：提高辅警收入\n" +
                "  * 离休：离休待遇\n" +
                "  * 优待抚恤：评残及伤残抚恤,烈士抚恤\n" +
                "- 其他类投诉：\n" +
                "  * 举报其他违法行为,不按合同约定履行,涉警民事纠纷,恶意举报诬告陷害交警,法院/检察院/复议机关/仲裁机关已审结案件\n";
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

}

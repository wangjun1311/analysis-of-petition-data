package com.buganle.petition.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.buganle.petition.entity.PetitionInfo;
import com.buganle.petition.mapper.PetitionInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;

/**
 * Author:WJ
 * Date:2026/3/12 16:37
 * Description:<>
 */
@Slf4j
@Service
public class PetitionInfoService {


    @Resource
    private PetitionInfoMapper petitionInfoMapper;

    @Resource
    private OpenAIService openAIService;


    public int processSubject() {
        int count = 0;
        while (petitionInfoMapper.countUnHandledSubject()>0) {
            long startTime = System.currentTimeMillis();
            int batchProcessSubject = batchProcessSubject();
            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime);
            double minutes = duration / 60000.0;
            log.info("--------------运行时间（分）: {}", minutes);
            count += batchProcessSubject;
        }
        return count;
    }

    public int processAppeal() {
        int count = 0;
        while (petitionInfoMapper.countUnHandledAppeal() > 0) {
            long startTime = System.currentTimeMillis();
            int batchProcessSubject = batchProcessAppeal();
            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime);
            double minutes = duration / 60000.0;
            log.info("--------------运行时间（分）: {}", minutes);
            count += batchProcessSubject;
        }
        return count;
    }

    public int processFocus() {
        int count = 0;
        while (petitionInfoMapper.countUnHandledFocus() > 0) {
            long startTime = System.currentTimeMillis();
            int batchProcessSubject = batchProcessFocus();
            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime);
            double minutes = duration / 60000.0;
            log.info("--------------运行时间（分）: {}", minutes);
            count += batchProcessSubject;
        }
        return count;
    }

    public int batchProcessSubject() {
        int count = 0;
        List<PetitionInfo> petitionInfoList = petitionInfoMapper.selectUnHandledSubject(5);
        // 处理当前批数据
        for (PetitionInfo petition : petitionInfoList) {
            try {
                // 调用大模型解析（耗时操作，事务已提交，锁已释放）
                String llmResult = openAIService.call(this.buildIdentityPrompt(petition.getContent()));
                log.info("{}--------------{}", petition.getId(), petition.getContent());
                log.info(llmResult);
                JSONObject analysisJson = JSONObject.parseObject(this.cleanJsonResponse(llmResult));

                // 5. 保存解析结果
                petition.setSubject(analysisJson.getString("identity"));
                petitionInfoMapper.updatePetitionSubject(petition);
                count ++;
            } catch (Exception e) {
                petitionInfoMapper.updatePetitionSubjectStatus(petition);
                log.error("处理数据失败：{}，原因：{}", petition.getId(), e.getMessage());
            }
        }
        return count;
    }

    public int batchProcessSubject1() {
        int count = 0;
        // 1. 查询待处理数据（增加超时控制和日志）
        List<PetitionInfo> petitionInfoList = petitionInfoMapper.selectUnHandledSubject(5);
        if (petitionInfoList == null || petitionInfoList.isEmpty()) {
            log.info("没有待处理的身份识别数据");
            return 0;
        }
        try {
            // 2. 构建批量提示词并调用大模型
            String llmResult = openAIService.call(this.buildIdentityPrompt1(petitionInfoList));
            if (StringUtils.isBlank(llmResult)) {
                log.error("大模型返回结果为空");
                petitionInfoMapper.batchUpdatePetitionSubjectStatus(petitionInfoList);
                return 0;
            }

            log.info("大模型返回结果: {}", llmResult);

            // 3. 清理和解析返回结果
            String cleanedResult = cleanJsonResponse(llmResult);
            JSONArray jsonArray = JSONObject.parseArray(cleanedResult);
            if (jsonArray == null || jsonArray.isEmpty()) {
                log.error("解析后的JSON数组为空，原始返回: {}", llmResult);
                petitionInfoMapper.batchUpdatePetitionSubjectStatus(petitionInfoList);
                return 0;
            }

            // 4. 构建ID到身份结果的映射
            HashMap<String, String> identityMap = new HashMap<>();
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject item = jsonArray.getJSONObject(i);
                String id = item.getString("id");
                String identity = item.getString("identity");
                if (StringUtils.isNotBlank(id) && StringUtils.isNotBlank(identity)) {
                    identityMap.put(id, identity);
                } else {
                    log.warn("解析结果中缺少id或identity字段: {}", item);
                }
            }

            log.info("成功解析到 {} 条身份识别结果", identityMap.size());
            // 5. 批量更新数据库（优化为批量更新）
            for (PetitionInfo petition : petitionInfoList) {
                if (identityMap.containsKey(String.valueOf(petition.getId()))) {
                    petition.setSubject(identityMap.get(String.valueOf(petition.getId())));
                    petitionInfoMapper.updatePetitionSubject(petition);
                    count ++;
                }else {
                    log.warn("未找到ID: {} 的身份识别结果", petition.getId());
                    petitionInfoMapper.updatePetitionSubjectStatus(petition);
                }
            }
        } catch (Exception e) {
            petitionInfoMapper.batchUpdatePetitionSubjectStatus(petitionInfoList);
            System.err.println("处理数据失败：" + petitionInfoList.get(0).getId() + "，原因：" + e.getMessage());
        }
        return count;
    }



    public int batchProcessAppeal() {
        List<PetitionInfo> petitionInfoList = petitionInfoMapper.selectUnHandledAppeal(5);
        // 处理当前批数据
        for (PetitionInfo petition : petitionInfoList) {
            try {
                // 调用大模型解析（耗时操作，事务已提交，锁已释放）
                String llmResult = openAIService.call(this.buildAppealPrompt(petition.getContent()));
                log.info("{}--------------{}", petition.getId(), petition.getContent());
                log.info(llmResult);
                JSONObject analysisJson = JSONObject.parseObject(this.cleanJsonResponse(llmResult));

                // 5. 保存解析结果
                petition.setAppealL1(analysisJson.getString("appeal_level1"));
                petition.setAppealL2(analysisJson.getString("appeal_level2"));
                petition.setAppealL3(analysisJson.getString("appeal_level3"));
                petitionInfoMapper.updatePetitionAppeal(petition);
            } catch (Exception e) {
                petitionInfoMapper.updatePetitionAppealStatus(petition);
                log.error("处理数据失败：{}，原因：{}", petition.getId(), e.getMessage());
            }
        }
        return petitionInfoList.size();
    }



    public int batchProcessFocus() {
        List<PetitionInfo> petitionInfoList = petitionInfoMapper.selectUnHandledFocus(5);
        // 处理当前批数据
        for (PetitionInfo petition : petitionInfoList) {
            try {
                // 调用大模型解析（耗时操作，事务已提交，锁已释放）
                String llmResult = openAIService.call(this.buildFocusPrompt(petition.getContent()));
                log.info("{}--------------{}", petition.getId(), petition.getContent());
                log.info(llmResult);
                JSONObject analysisJson = JSONObject.parseObject(this.cleanJsonResponse(llmResult));

                // 5. 保存解析结果
                petition.setFocusL1(analysisJson.getString("focus_level1"));
                petition.setFocusL2(analysisJson.getString("focus_level2"));
                petition.setFocusL3(analysisJson.getString("focus_level3"));
                petitionInfoMapper.updatePetitionFocus(petition);
            } catch (Exception e) {
                petitionInfoMapper.updatePetitionFocusStatus(petition);
                log.error("处理数据失败：{}，原因：{}", petition.getId(), e.getMessage());
            }
        }
        return petitionInfoList.size();
    }

    private String buildIdentityPrompt(String rawContent) {
        String identityEnum = "汽车驾驶人,货车驾驶人,校车驾驶人,摩托车驾驶人,电动自行车驾驶人,行人,驾照学习者,公司企业工作人员,交警,辅警,交警家属,其他";

        return "你是交管领域信访数据分析专家，请根据以下信访内容，识别信访所涉及当事人的身份。\n\n" +
                "【重要说明】\n" +
                "1. 整个信访内容是一个整体，请完整阅读后再做判断，不要被内容中的数字序号（如1、2、3、4）误导。这些序号只是用于列举，不代表多个不同的信访案件。\n" +
                "2. 只需要分析信访内容中和交管领域相关的内容就好。\n" +
                "3. 信访人可能是当事人本人，也可能是当事人的朋友或家属代为反映问题。无论信访人是谁，你需要识别的是【当事人的身份】，而不是信访人自己的身份。\n\n" +
                "【可选身份】\n" +
                "[" + identityEnum + "]\n\n" +
                "【输入信访内容】：\n" +
                rawContent + "\n\n" +
                "【输出要求】：\n" +
                "1. **重要：只输出纯JSON对象，不要有任何额外的解释、注释或文本。**\n" +
                "2. identity字段：字符串，从身份枚举中选择一个最匹配的，无法确定填\"其他\"。\n" +
                "示例输出格式：\n" +
                "{\"identity\": \"汽车驾驶人\"}";
    }

    private String buildIdentityPrompt1(List<PetitionInfo> petitionInfoList) {
        String identityEnum = "汽车驾驶人,货车驾驶人,校车驾驶人,摩托车驾驶人,电动自行车驾驶人,行人,驾照学习者,公司企业工作人员,交警,辅警,交警家属,其他";
        // 构建待分析的内容列表
        String itemsText = "";
        for (int i = 0; i < petitionInfoList.size(); i++) {
            PetitionInfo item = petitionInfoList.get(i);
            itemsText += "\n【条目" + (i + 1) + "】（ID: " + item.getId() + "）\n";
            itemsText += item.getContent() + "\n";
            itemsText += "---\n";
        }
        log.info(itemsText);
        return "你是交管领域信访数据分析专家，请根据以下信访内容，识别信访所涉及当事人的身份。\n\n" +
                "【重要说明】\n" +
                "1. 每条内容是独立的，请分别分析，不要混淆。\n" +
                "2. 只需要分析信访内容中和交管领域相关的内容就好。\n" +
                "3. 信访人可能是当事人本人，也可能是当事人的朋友或家属代为反映问题。无论信访人是谁，你需要识别的是【当事人的身份】，而不是信访人自己的身份。\n\n" +
                "【可选身份】\n" +
                "[" + identityEnum + "]\n\n" +
                "【待分析的信访内容】\n" +
                itemsText + "\n\n" +
                "【输出要求】：\n" +
                "1. 为每条内容输出一个JSON对象，将所有结果放入一个数组。\n" +
                "2. id字段：【重要】返回的id字段必须是上面提供的原始ID值，不能自己编造或使用序号。 \n" +
                "3. identity字段：字符串，从身份枚举中选择一个最匹配的，无法确定填\"其他\"。\n\n" +
                "【输出格式示例】\n" +
                "[\n" +
                "  {\"id\": 1, \"identity\": \"汽车驾驶人\"},\n" +
                "  {\"id\": 2, \"identity\": \"电动自行车驾驶人\"},\n" +
                "  {\"id\": 3, \"identity\": \"行人\"}\n" +
                "]";
    }

    /**
     * 构建群众诉求识别提示词
     * @param rawContent 原始信访内容
     * @return 提示词字符串
     */
    private String buildAppealPrompt(String rawContent) {
        String appealThreeLevels =
                "一、申诉求决类\n" +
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
                        "二、建议意见类\n" +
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
                        "三、检举控告类\n" +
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
                        "     - 为非法改装车\"开绿灯\"\n" +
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

        return "你是一个交管领域信访内容分类专家。请根据以下信访内容，识别群众的诉求（可多个）。\n\n" +
                "【重要说明】\n" +
                "1. 整个信访内容是一个整体，请完整阅读后再做判断，不要被内容中的数字序号（如1、2、3、4）误导。这些序号只是用于列举，不代表多个不同的信访案件。\n" +
                "2. 只需要分析信访内容中和交管领域相关的内容。\n\n" +
                "【分类体系】\n" +
                "层级说明：第一级为大类（申诉求决类/建议意见类/检举控告类），第二级为子类，第三级为具体诉求点。\n" +
                appealThreeLevels + "\n\n" +
                "【信访内容】\n" +
                rawContent + "\n\n" +
                "【输出要求】\n" +
                "1. **重要：只输出纯JSON对象，不要有任何额外的解释、注释或文本。\n" +
                "2. appeal_level1字段：数组，元素从\"申诉求决类,建议意见类,检举控告类\"中选择（可多个）。\n" +
                "3. appeal_level2字段：数组，元素从对应的二级子类中选择（与appeal_level1对应）。\n" +
                "4. appeal_level3字段：数组，元素从对应的三级具体诉求中选择（与appeal_level2对应）。\n\n" +
                "【输出格式示例】\n" +
                "{\n" +
                "  \"appeal_level1\": [\"申诉求决类\", \"检举控告类\"],\n" +
                "  \"appeal_level2\": [\"不服具体处理决定\", \"执法执勤违规类\"],\n" +
                "  \"appeal_level3\": [\"对交通事故责任认定不服\", \"选择性执法\"]\n" +
                "}";
    }

    /**
     * 构建信访焦点识别提示词
     * @param rawContent 原始信访内容
     * @return 提示词字符串
     */
    private String buildFocusPrompt(String rawContent) {
        String focusThreeLevels =
                "一、道路交通事故处理\n" +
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
                        "二、道路交通执勤执法\n" +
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
                        "三、机动车和驾驶人管理\n" +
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
                        "四、公安交通管理信息服务\n" +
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
                        "五、违法违纪类\n" +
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
                        "六、内部组织人事\n" +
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
                        "七、其他类投诉\n" +
                        "  1. 其他投诉\n" +
                        "     - 举报其他违法行为\n" +
                        "     - 不按合同约定履行\n" +
                        "     - 涉警民事纠纷\n" +
                        "     - 恶意举报、诬告陷害交警\n" +
                        "     - 法院、检察院、行政复议机关、仲裁机关已审结案件";

        return "你是一个交管领域信访内容分类专家。请根据以下信访内容，识别信访焦点（可多个）。\n\n" +
                "【重要说明】\n" +
                "1. 整个信访内容是一个整体，请完整阅读后再做判断，不要被内容中的数字序号（如1、2、3、4）误导。这些序号只是用于列举，不代表多个不同的信访案件。\n" +
                "2. 只需要分析信访内容中和交管领域相关的内容。\n\n" +
                "【分类体系】\n" +
                "层级说明：第一级为大类，第二级为子类，第三级为具体焦点描述。\n" +
                focusThreeLevels + "\n\n" +
                "【信访内容】\n" +
                rawContent + "\n\n" +
                "【输出要求】\n" +
                "1. **重要：只输出纯JSON对象，不要有任何额外的解释、注释或文本。\n" +
                "2. focus_level1字段：数组，元素从焦点一级类别中选择。\n" +
                "3. focus_level2字段：数组，元素从焦点二级类别中选择（与focus_level1对应）。\n" +
                "4. focus_level3字段：数组，元素从焦点三级具体描述中选择（与focus_level2对应）。\n\n" +
                "【输出格式示例】\n" +
                "{\n" +
                "  \"focus_level1\": [\"道路交通事故处理\", \"道路交通执勤执法\"],\n" +
                "  \"focus_level2\": [\"事故责任认定异议\", \"辅警单独执法\"],\n" +
                "  \"focus_level3\": [\"事故责任认定不公\", \"辅警单独开具罚单\"]\n" +
                "}";
    }


    private String cleanJsonResponse(String rawResponse) {
        // 去除前后空白
        String trimmed = rawResponse.trim();
        // 如果以 ```json 或 ``` 开头，去除之
        if (trimmed.startsWith("```json")) {
            trimmed = trimmed.substring(7);
        } else if (trimmed.startsWith("```")) {
            trimmed = trimmed.substring(3);
        }
        // 如果以 ``` 结尾，去除之
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.length() - 3);
        }
        // 再次去除可能的首尾空白
        return trimmed.trim();
    }

}

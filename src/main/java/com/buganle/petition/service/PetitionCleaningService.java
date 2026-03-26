package com.buganle.petition.service;

import com.buganle.petition.constant.*;
import com.buganle.petition.entity.PetitionCleanResult;
import com.buganle.petition.entity.RawPetitionData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Author:WJ
 * Date:2026/3/26 11:22
 * Description:<>
 */
@Service
public class PetitionCleaningService {

    @Autowired
    private OpenAIService llmClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PetitionCleanResult clean(RawPetitionData raw) {
        // 0. 预处理：标准化信访形式 (不走大模型)
        raw.preprocess();

        // 1. Level 1: 提取基础信息 + 确定复杂维度的"父类"
        PetitionCleanResult result = executeLevel1(raw);

        // 将预处理好的形式填入结果
        result.setPetitionFormStandard(raw.getFormTypeStandard());

        // 2. Level 2: 仅当 Level 1 识别出相关大类时，才进行细粒度打标
        if (!result.getAppealCategories().isEmpty() || !result.getDetailCategories().isEmpty()) {
            executeLevel2(raw.getContentRaw(), result);
        } else {
            result.setAppealTags(new ArrayList<>());
            result.setDetailTags(new ArrayList<>());
        }

        // 3. 最终校验 (防幻觉)
        validateTags(result);

        return result;
    }

    private PetitionCleanResult executeLevel1(RawPetitionData raw) {

        String prompt =
                "# Role\n" +
                        "公安交通信访数据分析专家。\n\n" +
                        "# Task\n" +
                        "分析信访内容，提取基础维度，并判断\"群众诉求\"和\"信访内容\"所属的【大类】。\n" +
                        "注意：不需要提取具体的细分标签，只需归类到大类即可。\n\n" +
                        "# Definitions\n" +
                        "## 主体身份候选\n" +
                        SubjectIdentity.buildPromptList() + "\n" +
                        "## 业务领域候选\n" +
                        BusinessDomain.buildPromptList() + "\n" +
                        "## 群众诉求大类\n" +
                        "- 申诉求决类: 不服具体决定、要求赔偿、复议诉讼等\n" +
                        "- 建议意见类: 优化建议、政策反馈\n" +
                        "- 检举控告类: 举报违规执法、廉政问题、不作为\n" +
                        "- 咨询求助类: 问流程、问法规、查进度\n" +
                        "## 信访内容大类\n" +
                        DetailCategory.buildCategoryPromptList() + "\n\n" +
                        "# Input Data\n" +
                        "内容: " + raw.getContentRaw() + "\n" +
                        "地点: " + raw.getLocationRaw() + "\n\n" +
                        "# Output Format (JSON Only)\n" +
                        "请严格仅返回 JSON 对象，不要包含 markdown 标记或其他文字：\n" +
                        "{\n" +
                        "  \"subject\": \"匹配上述主体身份名称\",\n" +
                        "  \"domain\": \"匹配上述业务领域名称\",\n" +
                        "  \"province\": \"从地点提取省份，如'广东省'\",\n" +
                        "  \"appeal_categories\": [\"大类名称1\", \"大类名称2\"],\n" +
                        "  \"detail_categories\": [\"大类名称A\", \"大类名称B\"]\n" +
                        "}";

        String response = llmClient.call(prompt);
        return parseLevel1Response(response);
    }

    private void executeLevel2(String content, PetitionCleanResult context) {

        // 1. 先构建动态候选列表部分
        String candidates = "";

        if (!context.getAppealCategories().isEmpty()) {
            candidates += "## 群众诉求细分标签 (仅从以下相关大类中选择)\n";
            for (String catName : context.getAppealCategories()) {
                AppealCategory cat = findAppealCategory(catName);
                if (cat != null) {
                    candidates += "【" + cat.getDisplayName() + "】\n";
                    candidates += AppealTag.buildPromptListByParent(cat) + "\n";
                }
            }
        }

        if (!context.getDetailCategories().isEmpty()) {
            candidates += "## 信访内容细节标签 (仅从以下相关大类中选择)\n";
            for (String catName : context.getDetailCategories()) {
                DetailCategory cat = findDetailCategory(catName);
                if (cat != null) {
                    candidates += "【" + cat.getDisplayName() + "】\n";
                    candidates += DetailTag.buildPromptListByParent(cat) + "\n";
                }
            }
        }

        // 2. 拼接完整 Prompt
        String prompt =
                "# Role\n" +
                        "信访数据标注专家。\n\n" +
                        "# Task\n" +
                        "根据内容，从下方的【候选细分标签列表】中选出所有匹配的标签（支持多选）。\n\n" +
                        "# Constraints\n" +
                        "1. 必须严格等于候选列表中的“标签名称”，严禁修改文字。\n" +
                        "2. 若无匹配，返回空数组 []。\n" +
                        "3. 仅输出 JSON 对象，不要包含 markdown 标记。\n\n" +
                        "# Candidates\n" +
                        candidates + "\n" +
                        "# Input Content\n" +
                        content + "\n\n" +
                        "# Output Format\n" +
                        "{\n" +
                        "  \"appeal_tags\": [\"标签名1\", \"标签名2\"],\n" +
                        "  \"detail_tags\": [\"标签名3\"]\n" +
                        "}";

        String response = llmClient.call(prompt);
        parseLevel2Response(response, context);
    }

    // --- 辅助方法 ---

    private PetitionCleanResult parseLevel1Response(String json) {
        // 使用 Jackson 解析...
        // 此处省略具体解析代码，需处理可能的前缀后缀
        PetitionCleanResult res = new PetitionCleanResult();
        // ... set fields ...
        return res;
    }

    private void parseLevel2Response(String json, PetitionCleanResult context) {
        // 解析并设置 context.setAppealTags(...) 和 context.setDetailTags(...)
    }

    private void validateTags(PetitionCleanResult res) {
        res.setAppealTags(res.getAppealTags().stream().filter(AppealTag::isValid).collect(Collectors.toList()));
        res.setDetailTags(res.getDetailTags().stream().filter(DetailTag::isValid).collect(Collectors.toList()));
    }

    private AppealCategory findAppealCategory(String name) {
        return Arrays.stream(AppealCategory.values()).filter(c -> c.getDisplayName().equals(name)).findFirst().orElse(null);
    }

    private DetailCategory findDetailCategory(String name) {
        return Arrays.stream(DetailCategory.values()).filter(c -> c.getDisplayName().equals(name)).findFirst().orElse(null);
    }
}

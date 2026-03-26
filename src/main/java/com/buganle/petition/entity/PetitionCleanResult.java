package com.buganle.petition.entity;

/**
 * Author:WJ
 * Date:2026/3/26 11:29
 * Description:<>
 */

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 信访数据清洗结果 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetitionCleanResult {

    // ================= Level 1: 基础维度 =================

    /**
     * 主体身份 (如: 汽车驾驶人)
     */
    private String subjectIdentity;

    /**
     * 业务领域 (如: 交通事故处理)
     */
    private String businessDomain;

    /**
     * 提取的省份 (如: 广东省)
     */
    private String province;

    /**
     * 标准化后的信访形式 (如: 12389热线，由Java预处理填入)
     */
    private String petitionFormStandard;

    /**
     * 群众诉求大类 (如: ["申诉求决类", "检举控告类"])
     */
    private List<String> appealCategories = new ArrayList<>();

    /**
     * 信访内容大类 (如: ["执法规范化问题", "服务态度与作风问题"])
     */
    private List<String> detailCategories = new ArrayList<>();

    // ================= Level 2: 细粒度标签 =================

    /**
     * 群众诉求细项标签 (如: ["申请撤销处罚", "举报廉政问题"])
     */
    private List<String> appealTags = new ArrayList<>();

    /**
     * 信访内容细节标签 (如: ["逐利执法/创收罚款", "言语粗暴/辱骂"])
     */
    private List<String> detailTags = new ArrayList<>();

    // ================= 元数据 =================

    /**
     * 置信度 (0.0 - 1.0)
     */
    private Float confidence;

    /**
     * 模型推理理由 (可选)
     */
    private String reasoning;
}

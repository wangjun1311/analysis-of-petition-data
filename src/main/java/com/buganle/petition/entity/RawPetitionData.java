package com.buganle.petition.entity;

import lombok.Data;

/**
 * Author:WJ
 * Date:2026/3/26 11:20
 * Description:<>
 */
@Data
public class RawPetitionData {
    private String contentRaw;      // 原始信访内容
    private String locationRaw;     // 原始地点
    private String formTypeRaw;     // 原始形式 (如："12389来电", "局长信箱", "来访")

    // 预处理字段：在传入大模型前，由 Java 代码转换好
    private String formTypeStandard; // 标准化形式 (如："12389热线", "网上信访")

    // 构造器中可加入自动转换逻辑
    public void preprocess() {
        if (this.formTypeRaw != null) {
            String lower = this.formTypeRaw.toLowerCase();
            if (lower.contains("12389") || lower.contains("热线")) {
                this.formTypeStandard = "12389热线";
            } else if (lower.contains("来访") || lower.contains("接待")) {
                this.formTypeStandard = "来访";
            } else if (lower.contains("信") || lower.contains("邮件") || lower.contains("信箱")) {
                this.formTypeStandard = "来信/网上信访";
            } else {
                this.formTypeStandard = "其他";
            }
        }
    }
}

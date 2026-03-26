package com.buganle.petition.constant;

// 群众诉求细项
public enum AppealTag {
    // --- 申诉求决类 ---
    TAG_APPEAL_REVOKE_PUNISH(AppealCategory.REQUEST_DECISION, "申请撤销处罚", "明确要求撤销罚款、扣分或吊销决定"),
    TAG_APPEAL_RECONSIDERATION(AppealCategory.REQUEST_DECISION, "申请行政复议", "明确提出启动行政复议程序"),
    TAG_APPEAL_LITIGATION(AppealCategory.REQUEST_DECISION, "提起行政诉讼", "表示要起诉或正在诉讼中"),
    TAG_APPEAL_COMPENSATION(AppealCategory.REQUEST_DECISION, "要求国家赔偿", "因执法错误导致损失，要求金钱赔偿"),
    TAG_APPEAL_RESTORE_STATUS(AppealCategory.REQUEST_DECISION, "要求恢复原状", "要求恢复驾照分值、返还扣押车辆证件等"),
    TAG_APPEAL_ACCELERATE(AppealCategory.REQUEST_DECISION, "要求加快办理", "投诉业务办理超时，要求尽快办结"),

    // --- 建议意见类 ---
    TAG_APPEAL_OPTIMIZE_SIGNAL(AppealCategory.SUGGESTION, "信号灯配时优化", "建议调整红绿灯时长或相位"),
    TAG_APPEAL_OPTIMIZE_MARKING(AppealCategory.SUGGESTION, "标志标线优化", "建议增设、修改或清除地面标线/标牌"),
    TAG_APPEAL_OPTIMIZE_ORG(AppealCategory.SUGGESTION, "交通组织优化", "建议调整单行线、转向限制、车道功能等"),
    TAG_APPEAL_POLICY_FEEDBACK(AppealCategory.SUGGESTION, "政策法规建议", "对现行交通法规或地方政策提出修改意见"),
    TAG_APPEAL_TECH_UPGRADE(AppealCategory.SUGGESTION, "系统设备升级", "建议升级交管APP、自助终端或监控系统"),

    // --- 检举控告类 ---
    TAG_APPEAL_REPORT_ENFORCEMENT(AppealCategory.REPORT_ACCUSATION, "举报执法违规", "举报具体的执法程序或行为违规"),
    TAG_APPEAL_REPORT_CORRUPTION(AppealCategory.REPORT_ACCUSATION, "举报廉政问题", "举报吃拿卡要、收受贿赂、勾结黄牛等"),
    TAG_APPEAL_REPORT_LAZINESS(AppealCategory.REPORT_ACCUSATION, "举报不作为/慢作为", "举报出警慢、推诿扯皮、不履行职责"),
    TAG_APPEAL_REPORT_ABUSE(AppealCategory.REPORT_ACCUSATION, "举报滥用职权", "举报选择性执法、报复性执法、过度执法"),

    // --- 咨询求助类 ---
    TAG_APPEAL_ASK_PROCESS(AppealCategory.CONSULTATION, "咨询办事流程", "询问如何办理某项业务"),
    TAG_APPEAL_ASK_LAW(AppealCategory.CONSULTATION, "咨询法律法规", "询问某行为是否违法或处罚依据"),
    TAG_APPEAL_ASK_PROGRESS(AppealCategory.CONSULTATION, "查询办理进度", "查询事故处理或业务审批的当前状态"),
    TAG_APPEAL_HELP_LOST(AppealCategory.CONSULTATION, "求助遗失补办", "咨询证件遗失后的补办途径");

    private final AppealCategory parent;
    private final String tagName;
    private final String definition;

    AppealTag(AppealCategory parent, String tagName, String definition) {
        this.parent = parent;
        this.tagName = tagName;
        this.definition = definition;
    }

    public String getTagName() {
        return tagName;
    }

    public AppealCategory getParent() {
        return parent;
    }

    public String getDefinition() {
        return definition;
    }

    public static String buildPromptListByParent(AppealCategory parent) {
        StringBuilder sb = new StringBuilder();
        for (AppealTag tag : values()) {
            if (tag.getParent() == parent) {
                sb.append("- ").append(tag.tagName).append(": ").append(tag.definition).append("\n");
            }
        }
        return sb.toString();
    }

    public static boolean isValid(String name) {
        for (AppealTag t : values()) if (t.tagName.equals(name)) return true;
        return false;
    }
}

package com.buganle.petition.constant;

// 群众诉求大类
public enum AppealCategory {
    REQUEST_DECISION("申诉求决类"),
    SUGGESTION("建议意见类"),
    REPORT_ACCUSATION("检举控告类"),
    CONSULTATION("咨询求助类");

    private final String displayName;

    AppealCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static String buildPromptList() {
        StringBuilder sb = new StringBuilder();
        for (AppealCategory a : values()) {
            sb.append("- ").append(a.displayName).append(": ").append(getDesc(a)).append("\n");
        }
        return sb.toString();
    }

    private static String getDesc(AppealCategory c) {
        switch (c) {
            case REQUEST_DECISION:
                return "不服具体行政行为，要求撤销、变更或赔偿";
            case SUGGESTION:
                return "对交通管理提出优化建议或政策反馈";
            case REPORT_ACCUSATION:
                return "举报民警违纪违法、执法不公或不作为";
            case CONSULTATION:
                return "询问办事流程、法规解释或进度查询";
            default:
                return "";
        }
    }
}

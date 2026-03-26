package com.buganle.petition.constant;

// 父级：内容细节大类
public enum DetailCategory {
    ACCIDENT_ISSUE("交通事故处理问题"),
    ENFORCEMENT_STD("执法规范化问题"),
    SERVICE_ATTITUDE("服务态度与作风问题"),
    EFFICIENCY_PROC("办事效率与程序问题"),
    FACILITY_ENV("交通设施与环境问题"),
    LICENSE_VEHICLE("车驾管业务具体问题"),
    INTERNAL_DISCIPLINE("内部纪律与队伍管理");

    private final String displayName;

    DetailCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }


    /**
     * 获取所有父级分类的 Prompt 描述 (用于 Level 1)
     */
    public static String buildCategoryPromptList() {
        StringBuilder sb = new StringBuilder();
        for (DetailCategory c : values()) {
            sb.append("- ").append(c.getDisplayName()).append("\n");
        }
        return sb.toString();
    }
}



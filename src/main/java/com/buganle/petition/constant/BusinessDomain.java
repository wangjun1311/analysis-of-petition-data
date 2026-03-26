package com.buganle.petition.constant;

// 业务领域
public enum BusinessDomain {
    ACCIDENT_HANDLE("交通事故处理"),
    ADMIN_PUNISH("行政处罚（罚款/扣分/吊销）"),
    COERCIVE_MEASURE("行政强制措施（扣车/扣证/拖移）"),
    VEHICLE_LICENSE("机动车登记/检验/号牌"),
    DRIVER_LICENSE("驾驶证申领/考试/审验"),
    TRAFFIC_FACILITY("交通信号灯/标志标线/监控"),
    INTERNAL_MGMT("队伍管理与纪律作风"),
    CIVIL_CONTRACT("对外民事合同/采购/施工"),
    POLICY_CONSULT("政策法规咨询"),
    OTHER("其他业务");

    private final String displayName;

    BusinessDomain(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static String buildPromptList() {
        StringBuilder sb = new StringBuilder();
        for (BusinessDomain b : values()) {
            sb.append("- ").append(b.displayName).append("\n");
        }
        return sb.toString();
    }
}

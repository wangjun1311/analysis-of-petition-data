package com.buganle.petition.constant;

// 主体身份
public enum SubjectIdentity {
    CAR_DRIVER("汽车驾驶人"),
    TRUCK_DRIVER("货车/客车驾驶人"),
    MOTORCYCLE_DRIVER("摩托车/电动车驾驶人"),
    PEDESTRIAN("行人"),
    DRIVING_LEARNER("驾校学员/考生"),
    VEHICLE_OWNER("车主（非驾驶人）"),
    TRANSPORT_COMPANY("运输企业负责人/安全员"),
    POLICE_OFFICER("在职民警"),
    AUXILIARY_POLICE("辅警/文职"),
    POLICE_FAMILY("民警家属"),
    LAWYER("律师/法律工作者"),
    MEDIA_REPORTER("媒体记者"),
    OTHER("其他人员");

    private final String displayName;

    SubjectIdentity(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static String buildPromptList() {
        StringBuilder sb = new StringBuilder();
        for (SubjectIdentity s : values()) {
            sb.append("- ").append(s.displayName).append("\n");
        }
        return sb.toString();
    }
}

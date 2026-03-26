package com.buganle.petition.constant;

// 子级：具体内容细节标签 (多标签，高颗粒度)
public enum DetailTag {
    // ================= 1. 交通事故处理问题 =================
    TAG_DET_ACC_RESP_DISPUTE(DetailCategory.ACCIDENT_ISSUE, "事故责任认定异议", "对交警划分的事故主次责、同等责、无责等结论不服"),
    TAG_DET_ACC_ESCAPE_DISPUTE(DetailCategory.ACCIDENT_ISSUE, "肇事逃逸认定争议", "对是否构成肇事逃逸、逃逸情节的认定有异议"),
    TAG_DET_ACC_EVIDENCE(DetailCategory.ACCIDENT_ISSUE, "证据采集/鉴定异议", "对现场勘查笔录、监控视频、车速/痕迹鉴定结果不认可"),
    TAG_DET_ACC_MEDICAL(DetailCategory.ACCIDENT_ISSUE, "伤残评定/医疗费争议", "对伤者伤残等级评定、医疗费用垫付或赔偿计算有异议"),
    TAG_DET_ACC_RELEASE_CAR(DetailCategory.ACCIDENT_ISSUE, "扣车/放车不及时", "事故处理完毕后，车辆扣留时间过长或放行手续繁琐"),
    TAG_DET_ACC_MEDIATION(DetailCategory.ACCIDENT_ISSUE, "调解不公/强制调解", "认为交警在损害赔偿调解中偏袒一方或强制达成调解"),
    TAG_DET_ACC_HIT_RUN(DetailCategory.ACCIDENT_ISSUE, "肇事追查不力", "投诉交警未尽力追查肇事逃逸车辆或嫌疑人"),

    // ================= 2. 执法规范化问题 =================
    TAG_DET_ENF_PROFIT(DetailCategory.ENFORCEMENT_STD, "逐利执法/创收罚款", "质疑执法目的是为了完成罚款指标，如设置隐蔽摄像头、钓鱼执法"),
    TAG_DET_ENF_SOLO_AUX(DetailCategory.ENFORCEMENT_STD, "辅警单独执法", "投诉辅警在没有正式民警带领和监督的情况下单独开具罚单或采取强制措施"),
    TAG_DET_ENF_NO_RECEIPT(DetailCategory.ENFORCEMENT_STD, "未出具法律文书", "实施处罚或扣车时，未当场出具处罚决定书、强制措施凭证或清单"),
    TAG_DET_ENF_PROC_ERROR(DetailCategory.ENFORCEMENT_STD, "执法程序违法", "未告知陈述申辩权、未出示执法证件、单人执法、超越管辖区域执法"),
    TAG_DET_ENF_OVER_PUNISH(DetailCategory.ENFORCEMENT_STD, "处罚过重/畸重", "认为违法行为轻微却顶格处罚，或未体现首违不罚原则"),
    TAG_DET_ENF_SELECTIVE(DetailCategory.ENFORCEMENT_STD, "选择性执法", "投诉交警只查处特定车辆（如外地车、货车），对同类违法行为视而不见"),
    TAG_DET_ENF_ILLEGAL_STOP(DetailCategory.ENFORCEMENT_STD, "违规拦截/逼停", "在非紧急情况下，采取危险方式拦截车辆或强行逼停"),
    TAG_DET_ENF_SEIZE_PROP(DetailCategory.ENFORCEMENT_STD, "扣押财物不规范", "扣车/扣证后未妥善保管导致损坏丢失，或索要高额停车费/拖车费"),

    // ================= 3. 服务态度与作风问题 =================
    TAG_DET_ATT_ROUGH(DetailCategory.SERVICE_ATTITUDE, "言语粗暴/辱骂", "执法或接待过程中使用脏话、讽刺挖苦、威胁恐吓语言"),
    TAG_DET_ATT_PHYSICAL(DetailCategory.SERVICE_ATTITUDE, "肢体冲突/暴力", "推搡、殴打当事人，或使用不必要的械具/武力"),
    TAG_DET_ATT_COLD(DetailCategory.SERVICE_ATTITUDE, "态度冷漠/敷衍", "面对群众咨询爱答不理、语气生硬、玩手机、不耐烦"),
    TAG_DET_ATT_BUREAU(DetailCategory.SERVICE_ATTITUDE, "官僚主义/耍特权", "摆官架子、门难进脸难看、对待群众颐指气使"),
    TAG_DET_ATT_DISCRIM(DetailCategory.SERVICE_ATTITUDE, "歧视性言行", "因地域、车型、职业等原因对当事人进行歧视性对待"),

    // ================= 4. 办事效率与程序问题 =================
    TAG_DET_EFF_DELAY(DetailCategory.EFFICIENCY_PROC, "办事拖延/超期", "事故认定书超时未出、业务办理超过法定时限、无故推迟"),
    TAG_DET_EFF_PUSH(DetailCategory.EFFICIENCY_PROC, "推诿扯皮/踢皮球", "不同部门或窗口之间互相推卸责任，让群众多头跑"),
    TAG_DET_EFF_ABSENT(DetailCategory.EFFICIENCY_PROC, "脱岗/缺位", "工作时间窗口无人值守、报警后长时间无人出警"),
    TAG_DET_EFF_INFO_ERR(DetailCategory.EFFICIENCY_PROC, "指引错误/误导", "工作人员提供错误的办事流程、地点或材料要求，导致群众白跑"),
    TAG_DET_EFF_SYS_DOWN(DetailCategory.EFFICIENCY_PROC, "系统故障未预案", "因交管系统故障导致业务停办，且无应急手工办理方案"),

    // ================= 5. 交通设施与环境问题 =================
    TAG_DET_FAC_SIGNAL(DetailCategory.FACILITY_ENV, "信号灯配时不合理", "红绿灯时长设置不当导致严重拥堵或频繁急刹"),
    TAG_DET_FAC_MARKING(DetailCategory.FACILITY_ENV, "标志标线不清/矛盾", "地面标线磨损不清、标志牌被遮挡、指示标志与标线冲突"),
    TAG_DET_FAC_CAMERA(DetailCategory.FACILITY_ENV, "监控设备故障/误拍", "电子眼角度偏差、时间错误、识别错误导致误罚"),
    TAG_DET_FAC_ROAD_COND(DetailCategory.FACILITY_ENV, "道路安全隐患", "路面坑洼、井盖缺失、护栏损坏未及时修复"),
    TAG_DET_FAC_PARKING(DetailCategory.FACILITY_ENV, "停车位规划不合理", "路边停车位设置影响通行，或缺乏必要停车资源"),

    // ================= 6. 车驾管业务具体问题 =================
    TAG_DET_LIC_EXAM(DetailCategory.LICENSE_VEHICLE, "考试安排/评判不公", "驾考预约难、考场秩序乱、考官评判标准不一或故意刁难"),
    TAG_DET_LIC_TEST(DetailCategory.LICENSE_VEHICLE, "体检/查验严苛", "驾驶员体检或车辆年检中，工作人员故意卡扣、刁难"),
    TAG_DET_LIC_PLATE(DetailCategory.LICENSE_VEHICLE, "选号/号牌发放问题", "选号系统故障、号牌资源分配不公、靓号疑似违规流出"),
    TAG_DET_LIC_TRANSFER(DetailCategory.LICENSE_VEHICLE, "转籍/过户困难", "车辆异地转籍、过户手续繁琐或被无故拒绝"),
    TAG_DET_LIC_SCORE(DetailCategory.LICENSE_VEHICLE, "学法减分/消分异常", "学法减分系统无法使用、消除违章记录受阻"),

    // ================= 7. 内部纪律与队伍管理 =================
    TAG_DET_INT_CORRUPT(DetailCategory.INTERNAL_DISCIPLINE, "收受贿赂/吃拿卡要", "举报民警或辅警索取钱财、接受宴请、收受礼品"),
    TAG_DET_INT_YELLOW(DetailCategory.INTERNAL_DISCIPLINE, "勾结黄牛/中介", "举报内部人员与非法中介勾结，代办业务牟利"),
    TAG_DET_INT_LEAK(DetailCategory.INTERNAL_DISCIPLINE, "泄露公民信息", "举报工作人员非法查询、泄露车主或驾驶人隐私信息"),
    TAG_DET_INT_MISCONDUCT(DetailCategory.INTERNAL_DISCIPLINE, "生活作风问题", "举报民警八小时外存在违背社会公德或违纪的行为");

    private final DetailCategory parent;
    private final String tagName;
    private final String definition;

    DetailTag(DetailCategory parent, String tagName, String definition) {
        this.parent = parent;
        this.tagName = tagName;
        this.definition = definition;
    }

    public String getTagName() {
        return tagName;
    }

    public DetailCategory getParent() {
        return parent;
    }

    public String getDefinition() {
        return definition;
    }

    /**
     * 根据父级分类构建 Prompt 列表
     */
    public static String buildPromptListByParent(DetailCategory parent) {
        StringBuilder sb = new StringBuilder();
        for (DetailTag tag : values()) {
            if (tag.getParent() == parent) {
                sb.append("- ").append(tag.tagName).append(": ").append(tag.definition).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * 校验标签名称是否合法
     */
    public static boolean isValid(String name) {
        for (DetailTag t : values()) {
            if (t.tagName.equals(name)) return true;
        }
        return false;
    }

}
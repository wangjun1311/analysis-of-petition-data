package com.buganle.petition.dto;

import lombok.Data;

/**
 * 信访数据查询参数 DTO
 * Author:WJ
 * Date:2026/3/31
 */
@Data
public class PetitionQueryDTO {
    
    /**
     * 页码（默认 1）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页条数（默认 20）
     */
    private Integer pageSize = 20;
    
    /**
     * 信访件编号（模糊查询）
     */
    private String number;
    
    /**
     * 姓名（模糊查询）
     */
    private String name;
    
    /**
     * 信访日期（精确匹配）
     */
    private String date;
    
    /**
     * 地点（模糊查询）
     */
    private String location;
    
    /**
     * 当事人身份（精确匹配）
     */
    private String subject;
    
    /**
     * 诉求一级分类（精确匹配）
     */
    private String appealL1;
    
    /**
     * 诉求二级分类（精确匹配）
     */
    private String appealL2;
    
    /**
     * 诉求三级分类（精确匹配）
     */
    private String appealL3;
    
    /**
     * 焦点一级分类（精确匹配）
     */
    private String focusL1;
    
    /**
     * 焦点二级分类（精确匹配）
     */
    private String focusL2;
    
    /**
     * 焦点三级分类（精确匹配）
     */
    private String focusL3;
    
    /**
     * 转换为 Map 对象
     * @return 参数 Map
     */
    public java.util.Map<String, Object> toMap() {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        if (number != null && !number.isEmpty()) map.put("number", number);
        if (name != null && !name.isEmpty()) map.put("name", name);
        if (date != null && !date.isEmpty()) map.put("date", date);
        if (location != null && !location.isEmpty()) map.put("location", location);
        if (subject != null && !subject.isEmpty()) map.put("subject", subject);
        if (appealL1 != null && !appealL1.isEmpty()) map.put("appealL1", appealL1);
        if (appealL2 != null && !appealL2.isEmpty()) map.put("appealL2", appealL2);
        if (appealL3 != null && !appealL3.isEmpty()) map.put("appealL3", appealL3);
        if (focusL1 != null && !focusL1.isEmpty()) map.put("focusL1", focusL1);
        if (focusL2 != null && !focusL2.isEmpty()) map.put("focusL2", focusL2);
        if (focusL3 != null && !focusL3.isEmpty()) map.put("focusL3", focusL3);
        return map;
    }
}

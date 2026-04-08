package com.buganle.petition.entity;

import lombok.Data;

/**
 * Author:WJ
 * Date:2026/3/12 16:02
 * Description:<>
 */
@Data
public class PetitionInfo {

    private Long id;

    private String number;

    private String name;

    private String date;

    private String location;
    private String violation;
    private String content;

    private String subject;
    private String appealL1;
    private String appealL2;
    private String appealL3;
    private String focusL1;
    private String focusL2;
    private String focusL3;
    private Integer status1;
    private Integer status2;
    private Integer status3;
}

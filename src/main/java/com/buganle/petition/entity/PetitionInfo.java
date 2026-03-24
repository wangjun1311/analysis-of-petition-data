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

    private String content;

    private String filed;

    private String violation;

    private String focus;

    private Integer status;
}

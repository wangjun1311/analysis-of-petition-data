package com.buganle.petition.controller;

import com.buganle.petition.service.PetitionInfoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * Author:WJ
 * Date:2026/3/12 16:59
 * Description:<>
 */

@RestController
@RequestMapping("/petition")
public class PetitionController {

    @Resource
    private PetitionInfoService petitionInfoService;

    /**
     * 批量处理接口（不变）
     */
    @GetMapping("/process")
    public String batchProcess() {
        int count = petitionInfoService.batchProcessUnHandledPetitions();
        return "批量处理完成，共处理 " + count + " 条数据";
    }

    /**
     * 批量处理接口（不变）
     */
    @GetMapping("/test")
    public String test() {
        String test = petitionInfoService.test();
        return test;
    }

}

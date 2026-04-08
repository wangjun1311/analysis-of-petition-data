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
    @GetMapping("/processSubject")
    public String processSubject() {
        System.out.println("-----------------------开始分析-----------------------");
        int count = petitionInfoService.processSubject();
        System.out.println("-----------------------分析完成-----------------------");
        return "批量处理完成，共处理 " + count + " 条数据";
    }

    /**
     * 批量处理接口（不变）
     */
    @GetMapping("/processAppeal")
    public String processAppeal() {
        System.out.println("-----------------------开始分析-----------------------");
        int count = petitionInfoService.processAppeal();
        return "批量处理完成，共处理 " + count + " 条数据";
    }

    /**
     * 批量处理接口（不变）
     */
    @GetMapping("/processFocus")
    public String processFocus() {
        System.out.println("-----------------------开始分析-----------------------");
        int count = petitionInfoService.processFocus();
        return "批量处理完成，共处理 " + count + " 条数据";
    }

}

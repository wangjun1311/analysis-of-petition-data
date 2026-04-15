package com.buganle.petition.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.buganle.petition.common.Result;
import com.buganle.petition.dto.PetitionQueryDTO;
import com.buganle.petition.entity.PetitionInfo;
import com.buganle.petition.service.PetitionInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * Author:WJ
 * Date:2026/3/12 16:59
 * Description:<>
 */
@Slf4j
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


    // ==================== 新增 RESTful API 接口 ====================

    /**
     * 获取信访数据列表（分页 + 筛选）
     * GET /api/petition/list
     */
    @PostMapping("/list")
    public Result<IPage<PetitionInfo>> getPetitionList(PetitionQueryDTO queryDTO) {
        try {
            // 直接使用 DTO 调用 Service 层
            IPage<PetitionInfo> page = petitionInfoService.queryPetitionList(queryDTO);
            return Result.success(page);
        } catch (Exception e) {
            log.error("查询信访列表失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取单条信访数据详情
     * GET /api/petition/{id}
     */
    @GetMapping("/{id}")
    public Result<PetitionInfo> getPetitionById(@PathVariable Long id) {
        try {
            PetitionInfo petition = petitionInfoService.getPetitionById(id);
            if (petition == null) {
                return Result.error(404, "未找到该信访记录");
            }
            return Result.success(petition);
        } catch (Exception e) {
            log.error("查询信访详情失败，id: {}", id, e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 更新信访数据
     * PUT /api/petition/{id}
     */
    @PutMapping("/{id}")
    public Result<Integer> updatePetition(@PathVariable Long id, @RequestBody PetitionInfo petitionInfo) {
        try {
            petitionInfo.setId(id);
            int result = petitionInfoService.updatePetition(petitionInfo);
            if (result > 0) {
                return Result.success("更新成功", result);
            } else {
                return Result.error("更新失败");
            }
        } catch (Exception e) {
            log.error("更新信访数据失败，id: {}", id, e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }

}

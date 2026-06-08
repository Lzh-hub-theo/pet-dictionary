package com.theo.cn.petdictionary.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.theo.cn.petdictionary.common.Result;
import com.theo.cn.petdictionary.common.constant.UserConstant;
import com.theo.cn.petdictionary.model.dto.DynamicCreateRequest;
import com.theo.cn.petdictionary.model.entity.AnimalDynamic;
import com.theo.cn.petdictionary.model.entity.User;
import com.theo.cn.petdictionary.service.AnimalDynamicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "偶遇打卡动态", description = "学生偶遇动物发布打卡动态与时间轴查询")
@RestController
@RequestMapping("/dynamics")
@RequiredArgsConstructor
public class DynamicController {

    private final AnimalDynamicService animalDynamicService;

    @Operation(summary = "发布打卡动态", description = "学生偶遇动物后发布一条打卡动态，userId从session中获取")
    @PostMapping
    public Result<AnimalDynamic> createDynamic(
            HttpSession session,
            @Valid @RequestBody DynamicCreateRequest request) {
        User user = (User) session.getAttribute(UserConstant.USER);
        return Result.success(animalDynamicService.createDynamic(user.getId(), request));
    }

    @Operation(summary = "查询动物动态时间轴", description = "按时间倒序查询某只动物的打卡动态列表")
    @GetMapping("/animal/{animalId}")
    public Result<Page<AnimalDynamic>> getDynamicsByAnimalId(
            @Parameter(description = "动物ID", required = true) @PathVariable Long animalId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(animalDynamicService.getDynamicsByAnimalId(animalId, pageNum, pageSize));
    }
}

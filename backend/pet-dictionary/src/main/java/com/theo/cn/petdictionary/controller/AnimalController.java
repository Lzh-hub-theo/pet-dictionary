package com.theo.cn.petdictionary.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.theo.cn.petdictionary.annotation.AuthCheck;
import com.theo.cn.petdictionary.common.Result;
import com.theo.cn.petdictionary.common.constant.UserConstant;
import com.theo.cn.petdictionary.model.dto.AnimalCreateRequest;
import com.theo.cn.petdictionary.model.dto.AnimalQueryRequest;
import com.theo.cn.petdictionary.model.dto.AnimalUpdateRequest;
import com.theo.cn.petdictionary.model.entity.Animal;
import com.theo.cn.petdictionary.model.enums.UserRoleEnum;
import com.theo.cn.petdictionary.service.AnimalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "动物图鉴管理", description = "校园流浪动物档案的增删改查与封面上传")
@RestController
@RequestMapping("/animals")
@RequiredArgsConstructor
public class AnimalController {

    private final AnimalService animalService;

    @Operation(summary = "录入动物档案", description = "管理员录入新发现的流浪动物信息")
    @PostMapping
    @AuthCheck(mustRole = UserConstant.ADMIN)
    public Result<Animal> createAnimal(@Valid @RequestBody AnimalCreateRequest request) {
        return Result.success(animalService.createAnimal(request));
    }

    @Operation(summary = "更新动物档案", description = "管理员更新动物档案信息")
    @PutMapping("/{id}")
    @AuthCheck(mustRole = UserConstant.ADMIN)
    public Result<Animal> updateAnimal(
            @Parameter(description = "动物ID", required = true) @PathVariable Long id,
            @Valid @RequestBody AnimalUpdateRequest request) {
        return Result.success(animalService.updateAnimal(id, request));
    }

    @Operation(summary = "删除动物档案", description = "管理员删除误填或无效的动物档案")
    @DeleteMapping("/{id}")
    @AuthCheck(mustRole = UserConstant.ADMIN)
    public Result<Void> deleteAnimal(
            @Parameter(description = "动物ID", required = true) @PathVariable Long id) {
        animalService.deleteAnimal(id);
        return Result.success();
    }

    @Operation(summary = "分页查询动物", description = "支持按名字模糊查询、按类型筛选，分页返回")
    @GetMapping
    public Result<Page<Animal>> queryAnimals(AnimalQueryRequest request) {
        return Result.success(animalService.queryAnimals(request));
    }

    @Operation(summary = "查询动物详情", description = "根据动物ID查询详细信息")
    @GetMapping("/{id}")
    public Result<Animal> getAnimalDetail(
            @Parameter(description = "动物ID", required = true) @PathVariable Long id) {
        return Result.success(animalService.getAnimalDetail(id));
    }

    @Operation(summary = "上传封面照片", description = "为动物上传封面照片")
    @PostMapping("/{id}/cover")
    public Result<Void> uploadCover(
            @Parameter(description = "动物ID", required = true) @PathVariable Long id,
            @Parameter(description = "封面图片文件", required = true) @RequestParam("file") MultipartFile file) {
        String coverImage = animalService.uploadCoverImage(id, file);
        animalService.updateCoverImage(id, coverImage);
        return Result.success();
    }
}

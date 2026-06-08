package com.theo.cn.petdictionary.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.theo.cn.petdictionary.common.BusinessException;
import com.theo.cn.petdictionary.manager.OssManager;
import com.theo.cn.petdictionary.model.dto.AnimalCreateRequest;
import com.theo.cn.petdictionary.model.dto.AnimalQueryRequest;
import com.theo.cn.petdictionary.model.dto.AnimalUpdateRequest;
import com.theo.cn.petdictionary.model.entity.Animal;
import com.theo.cn.petdictionary.mapper.AnimalMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import static com.theo.cn.petdictionary.common.constant.ImageConstant.IMAGE_DIR_PATH;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnimalService extends ServiceImpl<AnimalMapper, Animal> {

    private final OssManager ossManager;

    public String uploadCoverImage(Long id, MultipartFile file) {
        Animal animal = getById(id);
        if (animal == null) {
            throw new BusinessException("动物档案不存在");
        }
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (StringUtils.hasText(originalFilename) && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString() + extension;

        // 1. 保存到项目根目录下的 image 目录
        Path uploadDir = Paths.get(IMAGE_DIR_PATH);
        try {
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            Path localFilePath = uploadDir.resolve(filename);
            file.transferTo(localFilePath.toFile());
            log.info("文件已保存到本地: {}", localFilePath);
        } catch (IOException e) {
            throw new BusinessException("文件本地保存失败: " + e.getMessage());
        }

        // 2. 上传到阿里云OSS
        String ossObjectName = "animal/" + filename;
        String ossUrl;
        File localFile = uploadDir.resolve(filename).toFile();
        try (InputStream inputStream = new FileInputStream(localFile)) {
            ossUrl = ossManager.upload(ossObjectName, inputStream, file.getContentType());
        } catch (IOException e) {
            throw new BusinessException("读取本地文件失败: " + e.getMessage());
        }

        // 3. 上传成功后删除本地临时文件
        try {
            Files.delete(localFile.toPath());
            log.info("已删除本地临时文件: {}", localFile);
        } catch (IOException e) {
            log.warn("删除本地临时文件失败: {}", localFile, e);
        }

        return ossUrl;
    }

    public Animal createAnimal(AnimalCreateRequest request) {
        Animal animal = new Animal();
        animal.setName(request.getName());
        animal.setType(request.getType());
        animal.setArea(request.getArea());
        animal.setDescription(request.getDescription());
        save(animal);
        return animal;
    }

    public Animal updateAnimal(Long id, AnimalUpdateRequest request) {
        Animal animal = getById(id);
        if (animal == null) {
            throw new BusinessException("动物档案不存在");
        }
        if (StringUtils.hasText(request.getName())) {
            animal.setName(request.getName());
        }
        if (StringUtils.hasText(request.getType())) {
            animal.setType(request.getType());
        }
        if (request.getArea() != null) {
            animal.setArea(request.getArea());
        }
        if (request.getDescription() != null) {
            animal.setDescription(request.getDescription());
        }
        updateById(animal);
        return animal;
    }

    public void deleteAnimal(Long id) {
        Animal animal = getById(id);
        if (animal == null) {
            throw new BusinessException("动物档案不存在");
        }
        removeById(id);
    }

    public Page<Animal> queryAnimals(AnimalQueryRequest request) {
        Page<Animal> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<Animal> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(request.getName())) {
            wrapper.like(Animal::getName, request.getName());
        }
        if (StringUtils.hasText(request.getType())) {
            wrapper.eq(Animal::getType, request.getType());
        }
        wrapper.orderByDesc(Animal::getCreateTime);
        return page(page, wrapper);
    }

    public Animal getAnimalDetail(Long id) {
        Animal animal = getById(id);
        if (animal == null) {
            throw new BusinessException("动物档案不存在");
        }
        return animal;
    }

    public void updateCoverImage(Long id, String coverImage) {
        Animal animal = getById(id);
        if (animal == null) {
            throw new BusinessException("动物档案不存在");
        }
        animal.setCoverImage(coverImage);
        updateById(animal);
    }
}

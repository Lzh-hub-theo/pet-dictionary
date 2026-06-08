package com.theo.cn.petdictionary.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.theo.cn.petdictionary.common.BusinessException;
import com.theo.cn.petdictionary.model.dto.DynamicCreateRequest;
import com.theo.cn.petdictionary.model.entity.Animal;
import com.theo.cn.petdictionary.model.entity.AnimalDynamic;
import com.theo.cn.petdictionary.mapper.AnimalDynamicMapper;
import org.springframework.stereotype.Service;

@Service
public class AnimalDynamicService extends ServiceImpl<AnimalDynamicMapper, AnimalDynamic> {

    private final AnimalService animalService;

    public AnimalDynamicService(AnimalService animalService) {
        this.animalService = animalService;
    }

    public AnimalDynamic createDynamic(Long userId, DynamicCreateRequest request) {
        // 校验动物是否存在
        Animal animal = animalService.getById(request.getAnimalId());
        if (animal == null) {
            throw new BusinessException("动物档案不存在");
        }

        AnimalDynamic dynamic = new AnimalDynamic();
        dynamic.setAnimalId(request.getAnimalId());
        dynamic.setUserId(userId);
        dynamic.setContent(request.getContent());
        save(dynamic);
        return dynamic;
    }

    public Page<AnimalDynamic> getDynamicsByAnimalId(Long animalId, Integer pageNum, Integer pageSize) {
        Page<AnimalDynamic> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AnimalDynamic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnimalDynamic::getAnimalId, animalId);
        wrapper.orderByDesc(AnimalDynamic::getCreateTime);
        return page(page, wrapper);
    }
}

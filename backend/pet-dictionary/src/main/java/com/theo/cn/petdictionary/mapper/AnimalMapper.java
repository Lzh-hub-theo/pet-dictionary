package com.theo.cn.petdictionary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.theo.cn.petdictionary.model.entity.Animal;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AnimalMapper extends BaseMapper<Animal> {
}

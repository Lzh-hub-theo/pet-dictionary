package com.theo.cn.petdictionary.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "动物档案查询请求")
public class AnimalQueryRequest {
    @Schema(description = "动物名字（模糊查询）", example = "小橘")
    private String name;

    @Schema(description = "动物类型：CAT-猫，DOG-狗", example = "CAT")
    private String type;

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页条数", example = "10")
    private Integer pageSize = 10;
}

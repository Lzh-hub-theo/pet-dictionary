package com.theo.cn.petdictionary.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "动物档案创建请求")
public class AnimalCreateRequest {
    @Schema(description = "动物暂定名字", example = "小橘", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "动物名字不能为空")
    @Size(max = 100, message = "动物名字最长100个字符")
    private String name;

    @Schema(description = "动物类型：CAT-猫，DOG-狗", example = "CAT", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "动物类型不能为空")
    private String type;

    @Schema(description = "常驻区域", example = "图书馆草坪")
    @Size(max = 200, message = "常驻区域最长200个字符")
    private String area;

    @Schema(description = "描述信息", example = "一只很亲人的橘猫")
    private String description;
}

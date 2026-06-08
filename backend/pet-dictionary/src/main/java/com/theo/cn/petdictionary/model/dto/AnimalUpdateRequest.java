package com.theo.cn.petdictionary.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "动物档案更新请求")
public class AnimalUpdateRequest {
    @Schema(description = "动物暂定名字", example = "大橘")
    @Size(max = 100, message = "动物名字最长100个字符")
    private String name;

    @Schema(description = "动物类型：CAT-猫，DOG-狗", example = "CAT")
    private String type;

    @Schema(description = "常驻区域", example = "西区食堂")
    @Size(max = 200, message = "常驻区域最长200个字符")
    private String area;

    @Schema(description = "描述信息", example = "最近胖了不少")
    private String description;
}

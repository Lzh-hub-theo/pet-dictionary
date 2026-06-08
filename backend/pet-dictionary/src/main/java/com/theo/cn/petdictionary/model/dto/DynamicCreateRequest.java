package com.theo.cn.petdictionary.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "打卡动态创建请求")
public class DynamicCreateRequest {
    @Schema(description = "关联动物ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "动物ID不能为空")
    private Long animalId;

    @Schema(description = "打卡内容描述", example = "今天在教学楼下看到它了，喂了根猫条，精神状态良好", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "打卡内容不能为空")
    private String content;
}

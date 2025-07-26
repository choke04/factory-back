package com.equipment.common.core.domain.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WorkLoginBody {
    @NotBlank(message = "企业微信临时授权码不能为空")
    private String code;   // 前端通过企业微信 JS-SDK 获取的 code
    private String corpId; // 企业微信的 corpId
}

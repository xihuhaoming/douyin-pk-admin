package com.peisong.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MerchantCreateRequest(
        @NotBlank(message = "商户名称不能为空")
        @Size(max = 100, message = "商户名称不能超过100个字符")
        String name,

        @Size(max = 50, message = "联系人不能超过50个字符")
        String contactName,

        @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String contactPhone
) {
}

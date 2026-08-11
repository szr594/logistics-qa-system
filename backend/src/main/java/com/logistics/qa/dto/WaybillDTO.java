package com.logistics.qa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WaybillDTO {

    @NotBlank(message = "寄件人姓名不能为空")
    private String senderName;

    @NotBlank(message = "寄件人电话不能为空")
    private String senderPhone;

    @NotBlank(message = "寄件人地址不能为空")
    private String senderAddr;

    @NotBlank(message = "收件人姓名不能为空")
    private String receiverName;

    @NotBlank(message = "收件人电话不能为空")
    private String receiverPhone;

    @NotBlank(message = "收件人地址不能为空")
    private String receiverAddr;

    @NotBlank(message = "货物名称不能为空")
    private String cargoName;

    @NotNull(message = "货物重量不能为空")
    private BigDecimal cargoWeight;

    @NotNull(message = "货物体积不能为空")
    private BigDecimal cargoVolume;
}

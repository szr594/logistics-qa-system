package com.logistics.qa.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("waybills")
public class Waybill {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String waybillNo;

    private String senderName;

    private String senderPhone;

    private String senderAddr;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddr;

    private String cargoName;

    private BigDecimal cargoWeight;

    private BigDecimal cargoVolume;

    private String status;

    private BigDecimal fee;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

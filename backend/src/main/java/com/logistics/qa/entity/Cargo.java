package com.logistics.qa.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("cargo")
public class Cargo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String cargoName;

    private String cargoType;

    private BigDecimal weight;

    private BigDecimal volume;

    private String unit;

    private String description;
}

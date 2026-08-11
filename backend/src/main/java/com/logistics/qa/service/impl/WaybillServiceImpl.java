package com.logistics.qa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.qa.entity.Waybill;
import com.logistics.qa.mapper.WaybillMapper;
import com.logistics.qa.service.WaybillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class WaybillServiceImpl implements WaybillService {

    private static final Map<String, List<String>> ALLOWED_TRANSITIONS = new LinkedHashMap<>();

    static {
        ALLOWED_TRANSITIONS.put("待取件", Arrays.asList("已取件", "已取消"));
        ALLOWED_TRANSITIONS.put("已取件", Arrays.asList("运输中", "已取消"));
        ALLOWED_TRANSITIONS.put("运输中", Arrays.asList("已送达", "异常"));
        ALLOWED_TRANSITIONS.put("已送达", Arrays.asList("已签收", "异常"));
        ALLOWED_TRANSITIONS.put("已签收", Collections.emptyList());
        ALLOWED_TRANSITIONS.put("已取消", Collections.emptyList());
        ALLOWED_TRANSITIONS.put("异常", Arrays.asList("运输中", "已取消"));
    }

    @Autowired
    private WaybillMapper waybillMapper;

    @Override
    public Page<Waybill> getWaybillList(int page, int size, String status) {
        Page<Waybill> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Waybill> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Waybill::getStatus, status);
        }
        wrapper.orderByDesc(Waybill::getCreateTime);

        return waybillMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Waybill createWaybill(Waybill waybill) {
        waybill.setWaybillNo(generateWaybillNo());
        waybill.setFee(calculateFee(waybill.getCargoWeight(), waybill.getCargoVolume()));
        waybill.setStatus("待取件");
        waybill.setCreateTime(LocalDateTime.now());
        waybill.setUpdateTime(LocalDateTime.now());
        waybillMapper.insert(waybill);
        return waybill;
    }

    @Override
    public Waybill getWaybillByNo(String waybillNo) {
        return waybillMapper.selectByWaybillNo(waybillNo);
    }

    @Override
    public boolean updateStatus(String waybillNo, String status) {
        Waybill waybill = waybillMapper.selectByWaybillNo(waybillNo);
        if (waybill == null) {
            throw new RuntimeException("运单不存在");
        }

        String currentStatus = waybill.getStatus();
        List<String> allowedNext = ALLOWED_TRANSITIONS.get(currentStatus);
        if (allowedNext == null || !allowedNext.contains(status)) {
            throw new RuntimeException(
                    String.format("不允许从「%s」变更为「%s」，允许的下一状态：%s",
                            currentStatus, status,
                            allowedNext == null ? "无" : String.join("、", allowedNext)));
        }

        waybill.setStatus(status);
        waybill.setUpdateTime(LocalDateTime.now());
        return waybillMapper.updateById(waybill) > 0;
    }

    @Override
    public Waybill trackWaybill(String waybillNo) {
        Waybill waybill = waybillMapper.selectByWaybillNo(waybillNo);
        if (waybill == null) {
            throw new RuntimeException("运单号不存在");
        }
        return waybill;
    }

    @Override
    public List<Waybill> getWaybillsByPhone(String phone) {
        return waybillMapper.selectByPhone(phone);
    }

    private String generateWaybillNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "LQ" + timestamp + random;
    }

    private BigDecimal calculateFee(BigDecimal weight, BigDecimal volume) {
        BigDecimal weightFee = weight.multiply(new BigDecimal("5"));
        BigDecimal volumeFee = volume.multiply(new BigDecimal("2"));
        BigDecimal baseFee = new BigDecimal("10");

        BigDecimal maxFee = weightFee.max(volumeFee);
        return baseFee.add(maxFee);
    }
}

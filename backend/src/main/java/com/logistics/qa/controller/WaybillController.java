package com.logistics.qa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.qa.dto.WaybillDTO;
import com.logistics.qa.entity.Waybill;
import com.logistics.qa.service.WaybillService;
import com.logistics.qa.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/waybill")
public class WaybillController {

    @Autowired
    private WaybillService waybillService;

    @GetMapping("/list")
    public Result<Page<Waybill>> getWaybillList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        Page<Waybill> result = waybillService.getWaybillList(page, size, status);
        return Result.ok(result);
    }

    @PostMapping("/create")
    public Result<Waybill> createWaybill(@RequestBody WaybillDTO waybillDTO) {
        Waybill waybill = new Waybill();
        waybill.setSenderName(waybillDTO.getSenderName());
        waybill.setSenderPhone(waybillDTO.getSenderPhone());
        waybill.setSenderAddr(waybillDTO.getSenderAddr());
        waybill.setReceiverName(waybillDTO.getReceiverName());
        waybill.setReceiverPhone(waybillDTO.getReceiverPhone());
        waybill.setReceiverAddr(waybillDTO.getReceiverAddr());
        waybill.setCargoName(waybillDTO.getCargoName());
        waybill.setCargoWeight(waybillDTO.getCargoWeight());
        waybill.setCargoVolume(waybillDTO.getCargoVolume());

        Waybill created = waybillService.createWaybill(waybill);
        return Result.ok(created);
    }

    @GetMapping("/{waybillNo}")
    public Result<Waybill> getWaybillByNo(@PathVariable String waybillNo) {
        Waybill waybill = waybillService.getWaybillByNo(waybillNo);
        if (waybill == null) {
            return Result.error(404, "运单不存在");
        }
        return Result.ok(waybill);
    }

    @PutMapping("/status")
    public Result<Boolean> updateStatus(
            @RequestParam String waybillNo,
            @RequestParam String status) {
        try {
            boolean result = waybillService.updateStatus(waybillNo, status);
            return Result.ok(result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    @GetMapping("/track/{waybillNo}")
    public Result<Waybill> trackWaybill(@PathVariable String waybillNo) {
        try {
            Waybill waybill = waybillService.trackWaybill(waybillNo);
            return Result.ok(waybill);
        } catch (RuntimeException e) {
            return Result.error(404, e.getMessage());
        }
    }

    @GetMapping("/phone/{phone}")
    public Result<List<Waybill>> getByPhone(@PathVariable String phone) {
        List<Waybill> waybills = waybillService.getWaybillsByPhone(phone);
        return Result.ok(waybills);
    }
}

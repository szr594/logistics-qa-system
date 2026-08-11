package com.logistics.qa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.qa.entity.Waybill;

import java.util.List;

public interface WaybillService {

    Page<Waybill> getWaybillList(int page, int size, String status);

    Waybill createWaybill(Waybill waybill);

    Waybill getWaybillByNo(String waybillNo);

    boolean updateStatus(String waybillNo, String status);

    Waybill trackWaybill(String waybillNo);

    List<Waybill> getWaybillsByPhone(String phone);
}

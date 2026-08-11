package com.logistics.qa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.qa.entity.Waybill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WaybillMapper extends BaseMapper<Waybill> {

    @Select("SELECT * FROM waybills WHERE waybill_no = #{waybillNo}")
    Waybill selectByWaybillNo(String waybillNo);

    @Select("SELECT * FROM waybills WHERE sender_phone = #{phone} OR receiver_phone = #{phone}")
    List<Waybill> selectByPhone(String phone);
}

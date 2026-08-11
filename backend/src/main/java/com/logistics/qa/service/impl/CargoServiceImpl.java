package com.logistics.qa.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.qa.entity.Cargo;
import com.logistics.qa.mapper.CargoMapper;
import com.logistics.qa.service.CargoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CargoServiceImpl implements CargoService {

    @Autowired
    private CargoMapper cargoMapper;

    @Override
    public Page<Cargo> getCargoList(int page, int size) {
        Page<Cargo> pageParam = new Page<>(page, size);
        return cargoMapper.selectPage(pageParam, null);
    }

    @Override
    public Cargo createCargo(Cargo cargo) {
        cargoMapper.insert(cargo);
        return cargo;
    }

    @Override
    public boolean updateCargo(Cargo cargo) {
        return cargoMapper.updateById(cargo) > 0;
    }

    @Override
    public boolean deleteCargo(Long id) {
        return cargoMapper.deleteById(id) > 0;
    }
}

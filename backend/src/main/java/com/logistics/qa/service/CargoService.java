package com.logistics.qa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.qa.entity.Cargo;

public interface CargoService {

    Page<Cargo> getCargoList(int page, int size);

    Cargo createCargo(Cargo cargo);

    boolean updateCargo(Cargo cargo);

    boolean deleteCargo(Long id);
}

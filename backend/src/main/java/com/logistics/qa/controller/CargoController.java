package com.logistics.qa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.qa.entity.Cargo;
import com.logistics.qa.service.CargoService;
import com.logistics.qa.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cargo")
public class CargoController {

    @Autowired
    private CargoService cargoService;

    @GetMapping("/list")
    public Result<Page<Cargo>> getCargoList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Cargo> result = cargoService.getCargoList(page, size);
        return Result.ok(result);
    }

    @PostMapping("/create")
    public Result<Cargo> createCargo(@RequestBody Cargo cargo) {
        Cargo created = cargoService.createCargo(cargo);
        return Result.ok(created);
    }

    @PutMapping("/update")
    public Result<Boolean> updateCargo(@RequestBody Cargo cargo) {
        boolean result = cargoService.updateCargo(cargo);
        return Result.ok(result);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteCargo(@PathVariable Long id) {
        boolean result = cargoService.deleteCargo(id);
        return Result.ok(result);
    }
}

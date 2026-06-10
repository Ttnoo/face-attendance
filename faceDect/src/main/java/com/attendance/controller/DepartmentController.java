package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.entity.SysDepartment;
import com.attendance.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    public Result<List<SysDepartment>> list() {
        return Result.success(departmentService.list());
    }

    @GetMapping("/{id}")
    public Result<SysDepartment> getById(@PathVariable Long id) {
        return Result.success(departmentService.getById(id));
    }

    @PostMapping
    public Result<SysDepartment> create(@RequestBody SysDepartment department) {
        return Result.success(departmentService.create(department));
    }

    @PutMapping
    public Result<SysDepartment> update(@RequestBody SysDepartment department) {
        return Result.success(departmentService.update(department));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return Result.success();
    }
}

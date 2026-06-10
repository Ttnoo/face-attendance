package com.attendance.service.impl;

import com.attendance.entity.SysDepartment;
import com.attendance.mapper.SysDepartmentMapper;
import com.attendance.service.DepartmentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final SysDepartmentMapper departmentMapper;

    @Override
    public List<SysDepartment> list() {
        return departmentMapper.selectList(
                new LambdaQueryWrapper<SysDepartment>().orderByAsc(SysDepartment::getSortOrder)
        );
    }

    @Override
    public SysDepartment getById(Long id) {
        return departmentMapper.selectById(id);
    }

    @Override
    public SysDepartment create(SysDepartment department) {
        departmentMapper.insert(department);
        return department;
    }

    @Override
    public SysDepartment update(SysDepartment department) {
        departmentMapper.updateById(department);
        return department;
    }

    @Override
    public void delete(Long id) {
        departmentMapper.deleteById(id);
    }
}

package com.attendance.service;

import com.attendance.entity.SysDepartment;
import java.util.List;

public interface DepartmentService {
    List<SysDepartment> list();
    SysDepartment getById(Long id);
    SysDepartment create(SysDepartment department);
    SysDepartment update(SysDepartment department);
    void delete(Long id);
}

package com.attendance.service;

import com.attendance.dto.UserDTO;
import com.attendance.entity.SysUser;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface UserService {
    Page<SysUser> page(int page, int size, String keyword);
    SysUser getById(Long id);
    SysUser create(UserDTO dto);
    SysUser update(UserDTO dto);
    void delete(Long id);
    SysUser getByUsername(String username);
}

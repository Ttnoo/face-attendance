package com.attendance.dto;

import lombok.Data;

@Data
public class DepartmentDTO {
    private Long id;
    private String name;
    private Long parentId;
    private Integer sortOrder;
}

package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_face")
public class UserFace {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String faceImagePath;
    private byte[] featureData;
    private Integer status;
    private LocalDateTime createTime;
}

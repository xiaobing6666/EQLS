package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("edu_warning_record")
public class EduWarningRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private String warnType;
    private Integer warnLevel; // 1轻度 2中度 3重度
    private String warnDesc;
    private String semester;
    private Integer status; // 0未处理 1已处理
    private Long handlerId;
    private LocalDateTime handleTime;
    private String handleNote;
    private Long refId;
    private LocalDateTime createTime;
}

package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("edu_improvement")
public class EduImprovement {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long creatorId;
    private String creatorRole;
    private String targetType;
    private Long targetId;
    private String category;
    private String content;
    private Integer status; // 0待采纳 1已采纳 2已忽略
    private LocalDateTime createTime;
}

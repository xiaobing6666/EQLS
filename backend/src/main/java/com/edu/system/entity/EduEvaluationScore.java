package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("edu_evaluation_score")
public class EduEvaluationScore {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String targetType;
    private Long targetId;
    private String dimension;
    private BigDecimal score;
    private String semester;
    private LocalDateTime calcTime;
}

package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("edu_questionnaire_answer")
public class EduQuestionnaireAnswer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long questionnaireId;
    private Long studentId;
    private BigDecimal teachingScore;
    private BigDecimal contentScore;
    private BigDecimal interactionScore;
    private BigDecimal overallScore;
    private String comment;
    private LocalDateTime createTime;
}

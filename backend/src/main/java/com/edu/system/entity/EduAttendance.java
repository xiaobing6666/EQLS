package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("edu_attendance")
public class EduAttendance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long courseId;
    private LocalDate attendDate;
    private Integer status; // 1出勤 0缺勤 2请假 3迟到
    private String semester;
    private LocalDateTime createTime;
}

package com.edu.system.controller;

import com.edu.system.entity.EduWarningRecord;
import com.edu.system.mapper.EduWarningMapper;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warnings")
public class WarningController {

    @Autowired private EduWarningMapper warningMapper;

    @GetMapping
    public R<?> list() {
        return R.ok(warningMapper.selectAllWithInfo());
    }

    @GetMapping("/stats")
    public R<?> stats() {
        return R.ok(warningMapper.selectWarningStats());
    }

    @GetMapping("/student/{studentId}")
    public R<?> byStudent(@PathVariable Long studentId) {
        return R.ok(warningMapper.selectByStudent(studentId));
    }

    @GetMapping("/teacher/{teacherId}")
    public R<?> byTeacher(@PathVariable Long teacherId) {
        return R.ok(warningMapper.selectByTeacher(teacherId));
    }

    @PutMapping("/{id}/handle")
    public R<?> handle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        EduWarningRecord record = warningMapper.selectById(id);
        if (record == null) return R.fail("记录不存在");
        record.setStatus(1);
        record.setHandlerId(((Number) body.get("handlerId")).longValue());
        record.setHandleNote((String) body.get("handleNote"));
        record.setHandleTime(LocalDateTime.now());
        warningMapper.updateById(record);
        return R.ok();
    }

    @PostMapping
    public R<?> add(@RequestBody EduWarningRecord record) {
        warningMapper.insert(record);
        return R.ok(record);
    }
}

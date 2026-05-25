package com.edu.system.controller;

import com.edu.system.entity.EduImprovement;
import com.edu.system.mapper.EduImprovementMapper;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/improvement")
public class ImprovementController {

    @Autowired private EduImprovementMapper improvementMapper;

    @GetMapping
    public R<?> list(@RequestParam(required = false) String targetType,
                     @RequestParam(required = false) Integer status,
                     @RequestParam(required = false) Long creatorId,
                     @RequestParam(required = false) Long targetId) {
        return R.ok(improvementMapper.selectWithInfo(targetType, status, creatorId, targetId));
    }

    @PostMapping
    public R<?> add(@RequestBody EduImprovement improvement) {
        improvementMapper.insert(improvement);
        return R.ok(improvement);
    }

    @PutMapping("/{id}/status")
    public R<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        EduImprovement item = new EduImprovement();
        item.setId(id);
        item.setStatus(body.get("status"));
        improvementMapper.updateById(item);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        improvementMapper.deleteById(id);
        return R.ok();
    }
}

package com.edu.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.system.entity.EduClass;
import com.edu.system.mapper.EduClassMapper;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/classes")
public class ClassController {

    @Autowired
    private EduClassMapper classMapper;

    @GetMapping
    public R<?> list() {
        return R.ok(classMapper.selectList(new LambdaQueryWrapper<EduClass>().orderByAsc(EduClass::getId)));
    }
}

package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.system.entity.SysConfig;
import com.edu.system.mapper.SysConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SysConfigService {

    @Autowired
    private SysConfigMapper configMapper;

    public String getCurrentSemester() {
        return getValueByKey("current_semester");
    }

    public double[] getWeights(String key) {
        String val = getValueByKey(key);
        if (val == null || val.isEmpty()) return new double[0];
        String[] parts = val.split(",");
        double[] weights = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            weights[i] = Double.parseDouble(parts[i].trim());
        }
        return weights;
    }

    public int[] getWarningThresholds(String key) {
        String val = getValueByKey(key);
        if (val == null || val.isEmpty()) return new int[0];
        String[] parts = val.split(",");
        int[] thresholds = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            thresholds[i] = Integer.parseInt(parts[i].trim());
        }
        return thresholds;
    }

    public void updateConfig(String key, String value) {
        LambdaQueryWrapper<SysConfig> qw = new LambdaQueryWrapper<>();
        qw.eq(SysConfig::getConfigKey, key);
        SysConfig existing = configMapper.selectOne(qw);
        if (existing != null) {
            existing.setConfigValue(value);
            configMapper.updateById(existing);
        } else {
            SysConfig config = new SysConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            configMapper.insert(config);
        }
    }

    private String getValueByKey(String key) {
        return configMapper.getValueByKey(key);
    }
}

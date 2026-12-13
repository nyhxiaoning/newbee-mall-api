package ltd.newbee.mall.service.impl;

import ltd.newbee.mall.common.ServiceResultEnum;
import ltd.newbee.mall.dao.LiteraryDocMapper;
import ltd.newbee.mall.dao.LiteraryMaterialMapper;
import ltd.newbee.mall.dao.LiterarySettingMapper;
import ltd.newbee.mall.entity.LiterarySetting;
import ltd.newbee.mall.service.LiterarySettingService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LiterarySettingServiceImpl implements LiterarySettingService {

    @Resource
    private LiterarySettingMapper settingMapper;

    @Resource
    private LiteraryDocMapper docMapper;

    @Resource
    private LiteraryMaterialMapper materialMapper;

    @Override
    public Map<String, Object> getSettingsOverview() {
        List<LiterarySetting> list = settingMapper.selectAllSettings();
        Map<String, String> settings = list.stream()
                .collect(Collectors.toMap(LiterarySetting::getSettingKey, LiterarySetting::getSettingValue));

        Map<String, Object> storage = new HashMap<>(docMapper.selectStorageStats());
        storage.put("materialCount", materialMapper.selectMaterialCount());

        Map<String, Object> result = new HashMap<>(4);
        result.put("settings", settings);
        result.put("storage", storage);
        return result;
    }

    @Override
    public String saveSettings(Map<String, String> settings) {
        if (settings == null || settings.isEmpty()) {
            return ServiceResultEnum.OPERATE_ERROR.getResult();
        }
        for (Map.Entry<String, String> entry : settings.entrySet()) {
            if (entry.getKey() == null || entry.getKey().isEmpty()) {
                continue;
            }
            settingMapper.upsert(entry.getKey(), entry.getValue() == null ? "" : entry.getValue());
        }
        return ServiceResultEnum.SUCCESS.getResult();
    }
}

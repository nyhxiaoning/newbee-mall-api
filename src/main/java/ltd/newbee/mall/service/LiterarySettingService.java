package ltd.newbee.mall.service;

import java.util.Map;

public interface LiterarySettingService {

    /**
     * 返回设置键值 + 存储空间统计
     */
    Map<String, Object> getSettingsOverview();

    /**
     * 批量保存设置
     */
    String saveSettings(Map<String, String> settings);
}

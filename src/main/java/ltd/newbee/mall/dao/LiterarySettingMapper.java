package ltd.newbee.mall.dao;

import ltd.newbee.mall.entity.LiterarySetting;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LiterarySettingMapper {

    List<LiterarySetting> selectAllSettings();

    int upsert(@Param("settingKey") String settingKey, @Param("settingValue") String settingValue);
}

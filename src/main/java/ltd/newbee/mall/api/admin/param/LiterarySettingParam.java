package ltd.newbee.mall.api.admin.param;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 文学编辑室-设置保存参数（key-value）
 */
@Data
public class LiterarySettingParam implements Serializable {
    //设置键值对：editor_font_family / editor_font_size / autosave_enabled / export_format
    private Map<String, String> settings;
}

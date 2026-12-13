package ltd.newbee.mall.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 文学编辑室-设置（key-value）
 */
@Data
public class LiterarySetting {
    private Long settingId;

    private String settingKey;

    private String settingValue;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}

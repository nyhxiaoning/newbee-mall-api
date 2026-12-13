package ltd.newbee.mall.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 文学编辑室-标签
 */
@Data
public class LiteraryTag {
    private Long tagId;

    private String tagName;

    private String tagColor;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    // 非表字段：所属文稿id（查询文稿标签时填充）
    private Long docId;
}

package ltd.newbee.mall.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 文学编辑室-文稿
 */
@Data
public class LiteraryDoc {
    private Long docId;

    private Integer userId;

    private String title;

    private String content;

    private Integer wordCount;

    private Byte docType;

    private Byte isDeleted;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    // 非表字段：关联标签
    private List<LiteraryTag> tags;
}

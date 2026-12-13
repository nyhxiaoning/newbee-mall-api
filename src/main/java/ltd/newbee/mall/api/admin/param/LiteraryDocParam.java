package ltd.newbee.mall.api.admin.param;

import lombok.Data;

import java.io.Serializable;

/**
 * 文学编辑室-文稿新增/保存参数
 */
@Data
public class LiteraryDocParam implements Serializable {
    //标题
    private String title;
    //Markdown 内容
    private String content;
    //1草稿 2正式 3归档
    private Byte docType;
    //关联标签id数组
    private Long[] tagIds;
}

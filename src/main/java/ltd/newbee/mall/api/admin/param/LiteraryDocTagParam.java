package ltd.newbee.mall.api.admin.param;

import lombok.Data;

import java.io.Serializable;

/**
 * 文学编辑室-文稿标签绑定参数
 */
@Data
public class LiteraryDocTagParam implements Serializable {
    //标签id数组
    private Long[] tagIds;
}

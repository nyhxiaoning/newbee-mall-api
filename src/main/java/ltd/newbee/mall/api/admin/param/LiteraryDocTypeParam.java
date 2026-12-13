package ltd.newbee.mall.api.admin.param;

import lombok.Data;

import java.io.Serializable;

/**
 * 文学编辑室-文稿类型修改参数
 */
@Data
public class LiteraryDocTypeParam implements Serializable {
    //1草稿 2正式 3归档
    private Byte docType;
}

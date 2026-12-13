package ltd.newbee.mall.service;

import ltd.newbee.mall.entity.LiteraryDoc;
import ltd.newbee.mall.util.PageQueryUtil;
import ltd.newbee.mall.util.PageResult;

import java.util.List;

public interface LiteraryDocService {

    /**
     * 分页查询文稿（支持 docType/keyword/isDeleted/tagId 过滤）
     */
    PageResult getDocPage(PageQueryUtil pageUtil);

    /**
     * 最近 10 篇（工作台）
     */
    List<LiteraryDoc> getRecentDocs();

    /**
     * 文稿详情（含 tags 与 content）
     */
    LiteraryDoc getDocDetail(Long docId);

    /**
     * 新建文稿，返回 docId
     */
    Long saveDoc(LiteraryDoc doc, Long[] tagIds);

    /**
     * 保存/更新文稿
     */
    String updateDoc(LiteraryDoc doc, Long[] tagIds);

    /**
     * 移入回收站
     */
    Boolean recycleDocs(Long[] ids);

    /**
     * 从回收站恢复
     */
    Boolean restoreDocs(Long[] ids);

    /**
     * 永久删除
     */
    Boolean permanentDelete(Long[] ids);

    /**
     * 复制文稿，返回新 docId
     */
    Long copyDoc(Long docId);

    /**
     * 修改文稿类型
     */
    String changeDocType(Long docId, Byte docType);

    /**
     * 绑定标签
     */
    String setDocTags(Long docId, Long[] tagIds);
}

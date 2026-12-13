package ltd.newbee.mall.dao;

import ltd.newbee.mall.entity.LiteraryDoc;
import ltd.newbee.mall.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface LiteraryDocMapper {

    List<LiteraryDoc> selectDocList(PageQueryUtil pageUtil);

    int getTotalDocs(PageQueryUtil pageUtil);

    List<LiteraryDoc> findRecentDocs();

    LiteraryDoc selectByPrimaryKey(Long docId);

    int insertSelective(LiteraryDoc record);

    int updateByPrimaryKeySelective(LiteraryDoc record);

    int recycleDocs(@Param("ids") Long[] ids);

    int restoreDocs(@Param("ids") Long[] ids);

    int permanentDelete(@Param("ids") Long[] ids);

    int insertDocTag(@Param("docId") Long docId, @Param("tagId") Long tagId);

    int deleteDocTagByDocId(@Param("docId") Long docId);

    int deleteDocTagByTagId(@Param("tagId") Long tagId);

    int deleteDocTagByDocIds(@Param("ids") Long[] ids);

    Map<String, Object> selectStorageStats();
}

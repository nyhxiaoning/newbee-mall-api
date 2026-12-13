package ltd.newbee.mall.dao;

import ltd.newbee.mall.entity.LiteraryTag;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LiteraryTagMapper {

    List<LiteraryTag> selectAllTags();

    LiteraryTag selectByPrimaryKey(Long tagId);

    LiteraryTag selectByTagName(String tagName);

    int insertSelective(LiteraryTag record);

    int updateByPrimaryKeySelective(LiteraryTag record);

    int deleteByPrimaryKey(Long tagId);

    List<LiteraryTag> selectTagsByDocIds(@Param("docIds") List<Long> docIds);
}

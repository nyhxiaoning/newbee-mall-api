package ltd.newbee.mall.service;

import ltd.newbee.mall.entity.LiteraryTag;

import java.util.List;

public interface LiteraryTagService {

    List<LiteraryTag> getTagList();

    String saveTag(LiteraryTag tag);

    String updateTag(LiteraryTag tag);

    Boolean deleteTag(Long tagId);
}

package ltd.newbee.mall.service.impl;

import ltd.newbee.mall.common.ServiceResultEnum;
import ltd.newbee.mall.dao.LiteraryDocMapper;
import ltd.newbee.mall.dao.LiteraryTagMapper;
import ltd.newbee.mall.entity.LiteraryTag;
import ltd.newbee.mall.service.LiteraryTagService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class LiteraryTagServiceImpl implements LiteraryTagService {

    @Resource
    private LiteraryTagMapper tagMapper;

    @Resource
    private LiteraryDocMapper docMapper;

    @Override
    public List<LiteraryTag> getTagList() {
        return tagMapper.selectAllTags();
    }

    @Override
    public String saveTag(LiteraryTag tag) {
        if (tag.getTagName() == null || tag.getTagName().isEmpty()) {
            return "标签名称不能为空";
        }
        if (tag.getTagColor() == null || tag.getTagColor().isEmpty()) {
            tag.setTagColor("#409EFF");
        }
        if (tagMapper.selectByTagName(tag.getTagName()) != null) {
            return "已存在相同名称的标签";
        }
        if (tagMapper.insertSelective(tag) > 0) {
            return ServiceResultEnum.SUCCESS.getResult();
        }
        return ServiceResultEnum.DB_ERROR.getResult();
    }

    @Override
    public String updateTag(LiteraryTag tag) {
        LiteraryTag temp = tagMapper.selectByPrimaryKey(tag.getTagId());
        if (temp == null) {
            return ServiceResultEnum.DATA_NOT_EXIST.getResult();
        }
        if (tag.getTagName() != null && !tag.getTagName().isEmpty()) {
            LiteraryTag same = tagMapper.selectByTagName(tag.getTagName());
            if (same != null && !same.getTagId().equals(tag.getTagId())) {
                return "已存在相同名称的标签";
            }
            temp.setTagName(tag.getTagName());
        }
        if (tag.getTagColor() != null && !tag.getTagColor().isEmpty()) {
            temp.setTagColor(tag.getTagColor());
        }
        if (tagMapper.updateByPrimaryKeySelective(temp) > 0) {
            return ServiceResultEnum.SUCCESS.getResult();
        }
        return ServiceResultEnum.DB_ERROR.getResult();
    }

    @Override
    public Boolean deleteTag(Long tagId) {
        if (tagMapper.selectByPrimaryKey(tagId) == null) {
            return false;
        }
        //连带删除文稿-标签关联
        docMapper.deleteDocTagByTagId(tagId);
        return tagMapper.deleteByPrimaryKey(tagId) > 0;
    }
}

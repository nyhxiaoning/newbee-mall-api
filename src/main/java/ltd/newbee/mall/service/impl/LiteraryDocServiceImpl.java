package ltd.newbee.mall.service.impl;

import ltd.newbee.mall.common.ServiceResultEnum;
import ltd.newbee.mall.dao.LiteraryDocMapper;
import ltd.newbee.mall.dao.LiteraryTagMapper;
import ltd.newbee.mall.entity.LiteraryDoc;
import ltd.newbee.mall.entity.LiteraryTag;
import ltd.newbee.mall.service.LiteraryDocService;
import ltd.newbee.mall.util.PageQueryUtil;
import ltd.newbee.mall.util.PageResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class LiteraryDocServiceImpl implements LiteraryDocService {

    @Resource
    private LiteraryDocMapper docMapper;

    @Resource
    private LiteraryTagMapper tagMapper;

    private static final Pattern LATIN_WORD = Pattern.compile("[A-Za-z0-9]+");

    @Override
    public PageResult getDocPage(PageQueryUtil pageUtil) {
        List<LiteraryDoc> list = docMapper.selectDocList(pageUtil);
        int total = docMapper.getTotalDocs(pageUtil);
        fillTags(list);
        return new PageResult(list, total, pageUtil.getLimit(), pageUtil.getPage());
    }

    @Override
    public List<LiteraryDoc> getRecentDocs() {
        List<LiteraryDoc> list = docMapper.findRecentDocs();
        fillTags(list);
        return list;
    }

    @Override
    public LiteraryDoc getDocDetail(Long docId) {
        LiteraryDoc doc = docMapper.selectByPrimaryKey(docId);
        if (doc != null) {
            fillTags(Collections.singletonList(doc));
        }
        return doc;
    }

    @Override
    public Long saveDoc(LiteraryDoc doc, Long[] tagIds) {
        if (doc.getTitle() == null || doc.getTitle().isEmpty()) {
            doc.setTitle("无标题文稿");
        }
        if (doc.getDocType() == null) {
            doc.setDocType((byte) 1);
        }
        doc.setUserId(0);
        doc.setIsDeleted((byte) 0);
        doc.setWordCount(countWords(doc.getContent()));
        if (docMapper.insertSelective(doc) > 0) {
            if (tagIds != null) {
                setDocTags(doc.getDocId(), tagIds);
            }
            return doc.getDocId();
        }
        return null;
    }

    @Override
    public String updateDoc(LiteraryDoc doc, Long[] tagIds) {
        LiteraryDoc temp = docMapper.selectByPrimaryKey(doc.getDocId());
        if (temp == null) {
            return ServiceResultEnum.DATA_NOT_EXIST.getResult();
        }
        if (doc.getTitle() != null && !doc.getTitle().isEmpty()) {
            temp.setTitle(doc.getTitle());
        }
        if (doc.getContent() != null) {
            temp.setContent(doc.getContent());
            temp.setWordCount(countWords(doc.getContent()));
        }
        if (doc.getDocType() != null) {
            temp.setDocType(doc.getDocType());
        }
        if (docMapper.updateByPrimaryKeySelective(temp) > 0) {
            if (tagIds != null) {
                setDocTags(doc.getDocId(), tagIds);
            }
            return ServiceResultEnum.SUCCESS.getResult();
        }
        return ServiceResultEnum.DB_ERROR.getResult();
    }

    @Override
    public Boolean recycleDocs(Long[] ids) {
        if (ids == null || ids.length < 1) {
            return false;
        }
        return docMapper.recycleDocs(ids) > 0;
    }

    @Override
    public Boolean restoreDocs(Long[] ids) {
        if (ids == null || ids.length < 1) {
            return false;
        }
        return docMapper.restoreDocs(ids) > 0;
    }

    @Override
    public Boolean permanentDelete(Long[] ids) {
        if (ids == null || ids.length < 1) {
            return false;
        }
        docMapper.deleteDocTagByDocIds(ids);
        return docMapper.permanentDelete(ids) > 0;
    }

    @Override
    public Long copyDoc(Long docId) {
        LiteraryDoc src = docMapper.selectByPrimaryKey(docId);
        if (src == null) {
            return null;
        }
        LiteraryDoc copy = new LiteraryDoc();
        copy.setUserId(src.getUserId());
        copy.setTitle(src.getTitle() + " 副本");
        copy.setContent(src.getContent());
        copy.setWordCount(src.getWordCount());
        copy.setDocType(src.getDocType());
        copy.setIsDeleted((byte) 0);
        if (docMapper.insertSelective(copy) > 0) {
            List<LiteraryTag> tags = tagMapper.selectTagsByDocIds(Collections.singletonList(docId));
            for (LiteraryTag tag : tags) {
                docMapper.insertDocTag(copy.getDocId(), tag.getTagId());
            }
            return copy.getDocId();
        }
        return null;
    }

    @Override
    public String changeDocType(Long docId, Byte docType) {
        LiteraryDoc temp = docMapper.selectByPrimaryKey(docId);
        if (temp == null) {
            return ServiceResultEnum.DATA_NOT_EXIST.getResult();
        }
        temp.setDocType(docType);
        if (docMapper.updateByPrimaryKeySelective(temp) > 0) {
            return ServiceResultEnum.SUCCESS.getResult();
        }
        return ServiceResultEnum.DB_ERROR.getResult();
    }

    @Override
    public String setDocTags(Long docId, Long[] tagIds) {
        LiteraryDoc temp = docMapper.selectByPrimaryKey(docId);
        if (temp == null) {
            return ServiceResultEnum.DATA_NOT_EXIST.getResult();
        }
        docMapper.deleteDocTagByDocId(docId);
        if (tagIds != null && tagIds.length > 0) {
            for (Long tagId : tagIds) {
                docMapper.insertDocTag(docId, tagId);
            }
        }
        return ServiceResultEnum.SUCCESS.getResult();
    }

    private void fillTags(List<LiteraryDoc> docs) {
        if (docs == null || docs.isEmpty()) {
            return;
        }
        List<Long> docIds = docs.stream().map(LiteraryDoc::getDocId).collect(Collectors.toList());
        List<LiteraryTag> tags = tagMapper.selectTagsByDocIds(docIds);
        Map<Long, List<LiteraryTag>> tagMap = tags.stream()
                .collect(Collectors.groupingBy(LiteraryTag::getDocId));
        for (LiteraryDoc doc : docs) {
            doc.setTags(tagMap.getOrDefault(doc.getDocId(), new ArrayList<>()));
        }
    }

    /**
     * 统计字数：中文字符逐字计 1，英文/数字按单词计
     */
    public static int countWords(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (char c : content.toCharArray()) {
            if (Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN) {
                count++;
            }
        }
        Matcher matcher = LATIN_WORD.matcher(content);
        while (matcher.find()) {
            count++;
        }
        return count;
    }
}

package ltd.newbee.mall.service.impl;

import ltd.newbee.mall.common.ServiceResultEnum;
import ltd.newbee.mall.dao.LiteraryMaterialMapper;
import ltd.newbee.mall.entity.LiteraryMaterial;
import ltd.newbee.mall.service.LiteraryMaterialService;
import ltd.newbee.mall.util.PageQueryUtil;
import ltd.newbee.mall.util.PageResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class LiteraryMaterialServiceImpl implements LiteraryMaterialService {

    @Resource
    private LiteraryMaterialMapper materialMapper;

    @Override
    public PageResult getMaterialPage(PageQueryUtil pageUtil) {
        List<LiteraryMaterial> list = materialMapper.selectMaterialList(pageUtil);
        int total = materialMapper.getTotalMaterials(pageUtil);
        return new PageResult(list, total, pageUtil.getLimit(), pageUtil.getPage());
    }

    @Override
    public String saveMaterial(LiteraryMaterial material) {
        if (material.getContent() == null || material.getContent().isEmpty()) {
            return "素材内容不能为空";
        }
        if (material.getTitle() == null) {
            material.setTitle("");
        }
        if (material.getMaterialType() == null) {
            material.setMaterialType((byte) 0);
        }
        material.setIsDeleted((byte) 0);
        if (materialMapper.insertSelective(material) > 0) {
            return ServiceResultEnum.SUCCESS.getResult();
        }
        return ServiceResultEnum.DB_ERROR.getResult();
    }

    @Override
    public String updateMaterial(LiteraryMaterial material) {
        LiteraryMaterial temp = materialMapper.selectByPrimaryKey(material.getMaterialId());
        if (temp == null) {
            return ServiceResultEnum.DATA_NOT_EXIST.getResult();
        }
        if (material.getTitle() != null) {
            temp.setTitle(material.getTitle());
        }
        if (material.getContent() != null && !material.getContent().isEmpty()) {
            temp.setContent(material.getContent());
        }
        if (material.getMaterialType() != null) {
            temp.setMaterialType(material.getMaterialType());
        }
        if (materialMapper.updateByPrimaryKeySelective(temp) > 0) {
            return ServiceResultEnum.SUCCESS.getResult();
        }
        return ServiceResultEnum.DB_ERROR.getResult();
    }

    @Override
    public Boolean deleteMaterial(Long materialId) {
        if (materialMapper.selectByPrimaryKey(materialId) == null) {
            return false;
        }
        return materialMapper.deleteByPrimaryKey(materialId) > 0;
    }
}

package ltd.newbee.mall.dao;

import ltd.newbee.mall.entity.LiteraryMaterial;
import ltd.newbee.mall.util.PageQueryUtil;

import java.util.List;

public interface LiteraryMaterialMapper {

    List<LiteraryMaterial> selectMaterialList(PageQueryUtil pageUtil);

    int getTotalMaterials(PageQueryUtil pageUtil);

    LiteraryMaterial selectByPrimaryKey(Long materialId);

    int insertSelective(LiteraryMaterial record);

    int updateByPrimaryKeySelective(LiteraryMaterial record);

    int deleteByPrimaryKey(Long materialId);

    int selectMaterialCount();
}

package ltd.newbee.mall.service;

import ltd.newbee.mall.entity.LiteraryMaterial;
import ltd.newbee.mall.util.PageQueryUtil;
import ltd.newbee.mall.util.PageResult;

public interface LiteraryMaterialService {

    PageResult getMaterialPage(PageQueryUtil pageUtil);

    String saveMaterial(LiteraryMaterial material);

    String updateMaterial(LiteraryMaterial material);

    Boolean deleteMaterial(Long materialId);
}

package ltd.newbee.mall.api.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import ltd.newbee.mall.common.ServiceResultEnum;
import ltd.newbee.mall.config.annotation.TokenToAdminUser;
import ltd.newbee.mall.entity.AdminUserToken;
import ltd.newbee.mall.entity.LiteraryMaterial;
import ltd.newbee.mall.service.LiteraryMaterialService;
import ltd.newbee.mall.util.PageQueryUtil;
import ltd.newbee.mall.util.Result;
import ltd.newbee.mall.util.ResultGenerator;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 文学编辑室-素材管理
 */
@RestController
@Api(value = "v1", tags = "8-8.文学编辑室素材管理接口")
@RequestMapping("/manage-api/v1")
public class NewBeeAdminLiteraryMaterialAPI {

    @Resource
    private LiteraryMaterialService literaryMaterialService;

    /**
     * 素材列表
     */
    @GetMapping("/literary/materials")
    @ApiOperation(value = "素材列表", notes = "分页 + 关键字/类型过滤")
    public Result list(@RequestParam(required = false) @ApiParam("页码") Integer pageNumber,
                       @RequestParam(required = false) @ApiParam("每页条数") Integer pageSize,
                       @RequestParam(required = false) @ApiParam("关键字") String keyword,
                       @RequestParam(required = false) @ApiParam("类型：0其他 1短句 2金句 3典故") Byte materialType,
                       @TokenToAdminUser AdminUserToken adminUser) {
        if (pageNumber == null || pageNumber < 1 || pageSize == null || pageSize < 1) {
            return ResultGenerator.genFailResult("分页参数异常！");
        }
        Map params = new HashMap(8);
        params.put("page", pageNumber);
        params.put("limit", pageSize);
        if (keyword != null && !keyword.isEmpty()) {
            params.put("keyword", keyword);
        }
        if (materialType != null) {
            params.put("materialType", materialType);
        }
        return ResultGenerator.genSuccessResult(literaryMaterialService.getMaterialPage(new PageQueryUtil(params)));
    }

    /**
     * 新增素材
     */
    @PostMapping("/literary/materials")
    @ApiOperation(value = "新增素材", notes = "类型 + 标题 + 内容")
    public Result save(@RequestBody LiteraryMaterial material, @TokenToAdminUser AdminUserToken adminUser) {
        String result = literaryMaterialService.saveMaterial(material);
        if (ServiceResultEnum.SUCCESS.getResult().equals(result)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult(result);
    }

    /**
     * 修改素材
     */
    @PutMapping("/literary/materials/{materialId}")
    @ApiOperation(value = "修改素材", notes = "类型 + 标题 + 内容")
    public Result update(@PathVariable("materialId") Long materialId,
                         @RequestBody LiteraryMaterial material,
                         @TokenToAdminUser AdminUserToken adminUser) {
        material.setMaterialId(materialId);
        String result = literaryMaterialService.updateMaterial(material);
        if (ServiceResultEnum.SUCCESS.getResult().equals(result)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult(result);
    }

    /**
     * 删除素材
     */
    @DeleteMapping("/literary/materials/{materialId}")
    @ApiOperation(value = "删除素材", notes = "删除单条")
    public Result delete(@PathVariable("materialId") Long materialId, @TokenToAdminUser AdminUserToken adminUser) {
        if (literaryMaterialService.deleteMaterial(materialId)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult("删除失败");
    }
}

package ltd.newbee.mall.api.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import ltd.newbee.mall.common.ServiceResultEnum;
import ltd.newbee.mall.config.annotation.TokenToAdminUser;
import ltd.newbee.mall.entity.AdminUserToken;
import ltd.newbee.mall.entity.LiteraryTag;
import ltd.newbee.mall.service.LiteraryTagService;
import ltd.newbee.mall.util.Result;
import ltd.newbee.mall.util.ResultGenerator;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 文学编辑室-标签管理
 */
@RestController
@Api(value = "v1", tags = "8-8.文学编辑室标签管理接口")
@RequestMapping("/manage-api/v1")
public class NewBeeAdminLiteraryTagAPI {

    @Resource
    private LiteraryTagService literaryTagService;

    /**
     * 标签列表
     */
    @GetMapping("/literary/tags")
    @ApiOperation(value = "标签列表", notes = "全部标签")
    public Result list(@TokenToAdminUser AdminUserToken adminUser) {
        return ResultGenerator.genSuccessResult(literaryTagService.getTagList());
    }

    /**
     * 新增标签
     */
    @PostMapping("/literary/tags")
    @ApiOperation(value = "新增标签", notes = "名称 + 颜色")
    public Result save(@RequestBody LiteraryTag tag, @TokenToAdminUser AdminUserToken adminUser) {
        String result = literaryTagService.saveTag(tag);
        if (ServiceResultEnum.SUCCESS.getResult().equals(result)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult(result);
    }

    /**
     * 修改标签
     */
    @PutMapping("/literary/tags/{tagId}")
    @ApiOperation(value = "修改标签", notes = "名称 + 颜色")
    public Result update(@PathVariable("tagId") Long tagId,
                         @RequestBody LiteraryTag tag,
                         @TokenToAdminUser AdminUserToken adminUser) {
        tag.setTagId(tagId);
        String result = literaryTagService.updateTag(tag);
        if (ServiceResultEnum.SUCCESS.getResult().equals(result)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult(result);
    }

    /**
     * 删除标签
     */
    @DeleteMapping("/literary/tags/{tagId}")
    @ApiOperation(value = "删除标签", notes = "连带删除关联")
    public Result delete(@PathVariable("tagId") Long tagId, @TokenToAdminUser AdminUserToken adminUser) {
        if (literaryTagService.deleteTag(tagId)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult("删除失败");
    }
}

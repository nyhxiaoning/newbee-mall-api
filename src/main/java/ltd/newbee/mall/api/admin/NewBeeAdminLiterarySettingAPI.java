package ltd.newbee.mall.api.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import ltd.newbee.mall.api.admin.param.LiterarySettingParam;
import ltd.newbee.mall.common.ServiceResultEnum;
import ltd.newbee.mall.config.annotation.TokenToAdminUser;
import ltd.newbee.mall.entity.AdminUserToken;
import ltd.newbee.mall.service.LiterarySettingService;
import ltd.newbee.mall.util.Result;
import ltd.newbee.mall.util.ResultGenerator;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 文学编辑室-设置管理
 */
@RestController
@Api(value = "v1", tags = "8-8.文学编辑室设置管理接口")
@RequestMapping("/manage-api/v1")
public class NewBeeAdminLiterarySettingAPI {

    @Resource
    private LiterarySettingService literarySettingService;

    /**
     * 获取设置 + 存储空间统计
     */
    @GetMapping("/literary/settings")
    @ApiOperation(value = "设置概览", notes = "编辑器偏好 + 存储空间")
    public Result overview(@TokenToAdminUser AdminUserToken adminUser) {
        return ResultGenerator.genSuccessResult(literarySettingService.getSettingsOverview());
    }

    /**
     * 保存设置
     */
    @PutMapping("/literary/settings")
    @ApiOperation(value = "保存设置", notes = "批量 upsert")
    public Result save(@RequestBody LiterarySettingParam param, @TokenToAdminUser AdminUserToken adminUser) {
        String result = literarySettingService.saveSettings(param.getSettings());
        if (ServiceResultEnum.SUCCESS.getResult().equals(result)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult(result);
    }
}

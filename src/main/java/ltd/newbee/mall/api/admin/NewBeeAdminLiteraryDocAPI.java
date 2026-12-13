package ltd.newbee.mall.api.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import ltd.newbee.mall.api.admin.param.BatchIdParam;
import ltd.newbee.mall.api.admin.param.LiteraryDocParam;
import ltd.newbee.mall.api.admin.param.LiteraryDocTagParam;
import ltd.newbee.mall.api.admin.param.LiteraryDocTypeParam;
import ltd.newbee.mall.common.ServiceResultEnum;
import ltd.newbee.mall.config.annotation.TokenToAdminUser;
import ltd.newbee.mall.entity.AdminUserToken;
import ltd.newbee.mall.entity.LiteraryDoc;
import ltd.newbee.mall.service.LiteraryDocService;
import ltd.newbee.mall.util.PageQueryUtil;
import ltd.newbee.mall.util.Result;
import ltd.newbee.mall.util.ResultGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * 文学编辑室-文稿管理
 */
@RestController
@Api(value = "v1", tags = "8-8.文学编辑室文稿管理接口")
@RequestMapping("/manage-api/v1")
public class NewBeeAdminLiteraryDocAPI {

    private static final Logger logger = LoggerFactory.getLogger(NewBeeAdminLiteraryDocAPI.class);

    @Resource
    private LiteraryDocService literaryDocService;

    /**
     * 列表（分页 + 过滤）
     */
    @GetMapping("/literary/docs")
    @ApiOperation(value = "文稿列表", notes = "分页、类型、关键字、回收站、标签过滤")
    public Result list(@RequestParam(required = false) @ApiParam("页码") Integer pageNumber,
                       @RequestParam(required = false) @ApiParam("每页条数") Integer pageSize,
                       @RequestParam(required = false) @ApiParam("类型：1草稿 2正式 3归档") Byte docType,
                       @RequestParam(required = false) @ApiParam("关键字") String keyword,
                       @RequestParam(required = false) @ApiParam("是否回收站：0正常 1回收站") Byte isDeleted,
                       @RequestParam(required = false) @ApiParam("标签id") Long tagId,
                       @TokenToAdminUser AdminUserToken adminUser) {
        if (pageNumber == null || pageNumber < 1 || pageSize == null || pageSize < 1) {
            return ResultGenerator.genFailResult("分页参数异常！");
        }
        Map params = new HashMap(8);
        params.put("page", pageNumber);
        params.put("limit", pageSize);
        if (docType != null) {
            params.put("docType", docType);
        }
        if (keyword != null && !keyword.isEmpty()) {
            params.put("keyword", keyword);
        }
        if (isDeleted != null) {
            params.put("isDeleted", isDeleted);
        }
        if (tagId != null) {
            params.put("tagId", tagId);
        }
        return ResultGenerator.genSuccessResult(literaryDocService.getDocPage(new PageQueryUtil(params)));
    }

    /**
     * 最近 10 篇（工作台）
     */
    @GetMapping("/literary/docs/recent")
    @ApiOperation(value = "最近文稿", notes = "最近 10 篇")
    public Result recent(@TokenToAdminUser AdminUserToken adminUser) {
        return ResultGenerator.genSuccessResult(literaryDocService.getRecentDocs());
    }

    /**
     * 详情
     */
    @GetMapping("/literary/docs/{docId}")
    @ApiOperation(value = "文稿详情", notes = "含内容与标签")
    public Result info(@PathVariable("docId") Long docId, @TokenToAdminUser AdminUserToken adminUser) {
        LiteraryDoc doc = literaryDocService.getDocDetail(docId);
        if (doc == null) {
            return ResultGenerator.genFailResult(ServiceResultEnum.DATA_NOT_EXIST.getResult());
        }
        return ResultGenerator.genSuccessResult(doc);
    }

    /**
     * 新建
     */
    @PostMapping("/literary/docs")
    @ApiOperation(value = "新建文稿", notes = "返回 docId")
    public Result save(@RequestBody LiteraryDocParam param, @TokenToAdminUser AdminUserToken adminUser) {
        LiteraryDoc doc = new LiteraryDoc();
        doc.setTitle(param.getTitle());
        doc.setContent(param.getContent());
        doc.setDocType(param.getDocType());
        Long docId = literaryDocService.saveDoc(doc, param.getTagIds());
        if (docId == null) {
            return ResultGenerator.genFailResult("新建失败");
        }
        return ResultGenerator.genSuccessResult(docId);
    }

    /**
     * 保存/更新
     */
    @PutMapping("/literary/docs/{docId}")
    @ApiOperation(value = "保存文稿", notes = "标题、内容、类型、标签")
    public Result update(@PathVariable("docId") Long docId,
                         @RequestBody LiteraryDocParam param,
                         @TokenToAdminUser AdminUserToken adminUser) {
        LiteraryDoc doc = new LiteraryDoc();
        doc.setDocId(docId);
        doc.setTitle(param.getTitle());
        doc.setContent(param.getContent());
        doc.setDocType(param.getDocType());
        String result = literaryDocService.updateDoc(doc, param.getTagIds());
        if (ServiceResultEnum.SUCCESS.getResult().equals(result)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult(result);
    }

    /**
     * 移入回收站（批量）
     */
    @DeleteMapping("/literary/docs")
    @ApiOperation(value = "移入回收站", notes = "批量")
    public Result recycle(@RequestBody BatchIdParam batchIdParam, @TokenToAdminUser AdminUserToken adminUser) {
        if (batchIdParam == null || batchIdParam.getIds() == null || batchIdParam.getIds().length < 1) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        if (literaryDocService.recycleDocs(batchIdParam.getIds())) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult("删除失败");
    }

    /**
     * 恢复（从回收站）
     */
    @PostMapping("/literary/docs/restore")
    @ApiOperation(value = "恢复文稿", notes = "批量")
    public Result restore(@RequestBody BatchIdParam batchIdParam, @TokenToAdminUser AdminUserToken adminUser) {
        if (batchIdParam == null || batchIdParam.getIds() == null || batchIdParam.getIds().length < 1) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        if (literaryDocService.restoreDocs(batchIdParam.getIds())) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult("恢复失败");
    }

    /**
     * 永久删除
     */
    @DeleteMapping("/literary/docs/permanent")
    @ApiOperation(value = "永久删除", notes = "批量")
    public Result permanentDelete(@RequestBody BatchIdParam batchIdParam, @TokenToAdminUser AdminUserToken adminUser) {
        if (batchIdParam == null || batchIdParam.getIds() == null || batchIdParam.getIds().length < 1) {
            return ResultGenerator.genFailResult("参数异常！");
        }
        if (literaryDocService.permanentDelete(batchIdParam.getIds())) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult("删除失败");
    }

    /**
     * 复制
     */
    @PostMapping("/literary/docs/{docId}/copy")
    @ApiOperation(value = "复制文稿", notes = "返回新 docId")
    public Result copy(@PathVariable("docId") Long docId, @TokenToAdminUser AdminUserToken adminUser) {
        Long newDocId = literaryDocService.copyDoc(docId);
        if (newDocId == null) {
            return ResultGenerator.genFailResult(ServiceResultEnum.DATA_NOT_EXIST.getResult());
        }
        return ResultGenerator.genSuccessResult(newDocId);
    }

    /**
     * 修改类型
     */
    @PutMapping("/literary/docs/{docId}/type")
    @ApiOperation(value = "修改文稿类型", notes = "1草稿 2正式 3归档")
    public Result changeType(@PathVariable("docId") Long docId,
                             @RequestBody LiteraryDocTypeParam param,
                             @TokenToAdminUser AdminUserToken adminUser) {
        if (param.getDocType() == null || param.getDocType() < 1 || param.getDocType() > 3) {
            return ResultGenerator.genFailResult("文稿类型参数异常！");
        }
        String result = literaryDocService.changeDocType(docId, param.getDocType());
        if (ServiceResultEnum.SUCCESS.getResult().equals(result)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult(result);
    }

    /**
     * 绑定标签
     */
    @PostMapping("/literary/docs/{docId}/tags")
    @ApiOperation(value = "绑定标签", notes = "覆盖式绑定")
    public Result setTags(@PathVariable("docId") Long docId,
                          @RequestBody LiteraryDocTagParam param,
                          @TokenToAdminUser AdminUserToken adminUser) {
        String result = literaryDocService.setDocTags(docId, param.getTagIds());
        if (ServiceResultEnum.SUCCESS.getResult().equals(result)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult(result);
    }

    /**
     * 导出 Markdown
     */
    @GetMapping("/literary/docs/{docId}/export")
    @ApiOperation(value = "导出 Markdown", notes = "下载 .md 文件")
    public void export(@PathVariable("docId") Long docId,
                       @RequestParam(defaultValue = "md") @ApiParam("导出格式") String format,
                       @TokenToAdminUser AdminUserToken adminUser,
                       HttpServletResponse response) throws IOException {
        LiteraryDoc doc = literaryDocService.getDocDetail(docId);
        if (doc == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String safeTitle = doc.getTitle().replaceAll("[\\\\/:*?\"<>|]", "_");
        String fileName = URLEncoder.encode(safeTitle + ".md", "UTF-8");
        response.setContentType("text/markdown;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);
        response.getWriter().write(doc.getContent() == null ? "" : doc.getContent());
        response.getWriter().flush();
    }
}

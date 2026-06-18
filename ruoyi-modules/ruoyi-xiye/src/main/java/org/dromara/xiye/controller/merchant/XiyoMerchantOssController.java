package org.dromara.xiye.controller.merchant;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.web.core.BaseController;
import org.dromara.system.domain.SysOssExt;
import org.dromara.system.domain.vo.SysOssVo;
import org.dromara.system.service.ISysOssService;
import org.dromara.xiye.service.IXiyoMerchantService;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 西野序商户端文件上传。
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/merchant/oss")
public class XiyoMerchantOssController extends BaseController {

    private final IXiyoMerchantService xiyoMerchantService;
    private final ISysOssService ossService;

    /**
     * 商户端上传图片到 OSS。
     */
    @Log(title = "西野序商户端文件上传", businessType = BusinessType.INSERT)
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<MerchantOssUploadVo> upload(@RequestPart("file") MultipartFile file,
                                         @RequestParam(value = "ossExt", required = false) String ossExtJson) {
        xiyoMerchantService.queryContext();
        SysOssVo oss = ossService.upload(file, JsonUtils.parseObject(ossExtJson, SysOssExt.class));
        return R.ok(new MerchantOssUploadVo(oss.getUrl(), oss.getOriginalName(), oss.getOssId().toString()));
    }

    /**
     * OSS 上传响应对象。
     *
     * @param url      文件访问地址
     * @param fileName 原始文件名
     * @param ossId    OSS 对象 ID
     */
    public record MerchantOssUploadVo(String url, String fileName, String ossId) {
    }
}

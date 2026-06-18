package org.dromara.xiye.controller.platform;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.AiConfigBo;
import org.dromara.xiye.domain.vo.AiConfigTestVo;
import org.dromara.xiye.domain.vo.AiConfigVo;
import org.dromara.xiye.service.IXiyoAiConfigService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 西野序平台 AI 接口配置。
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/platform/aiConfig")
public class XiyoPlatformAiConfigController extends BaseController {

    private final IXiyoAiConfigService xiyoAiConfigService;

    /**
     * 获取 AI 接口配置。
     *
     * @return AI接口配置
     */
    @SaCheckPermission("xiye:platform:aiConfig:query")
    @GetMapping
    public R<AiConfigVo> getConfig() {
        return R.ok(xiyoAiConfigService.getConfig());
    }

    /**
     * 保存 AI 接口配置。
     *
     * @param bo 配置请求
     * @return 保存后的配置
     */
    @SaCheckPermission("xiye:platform:aiConfig:edit")
    @Log(title = "西野序AI接口配置", businessType = BusinessType.UPDATE, isSaveRequestData = false)
    @RepeatSubmit()
    @PutMapping
    public R<AiConfigVo> saveConfig(@Validated @RequestBody AiConfigBo bo) {
        return R.ok(xiyoAiConfigService.saveConfig(bo));
    }

    /**
     * 测试 AI 接口连接。
     *
     * @param bo 可选临时配置
     * @return 测试结果
     */
    @SaCheckPermission("xiye:platform:aiConfig:test")
    @Log(title = "西野序AI接口连接测试", businessType = BusinessType.OTHER, isSaveRequestData = false)
    @RepeatSubmit()
    @PostMapping("/test")
    public R<AiConfigTestVo> testConnection(@RequestBody(required = false) AiConfigBo bo) {
        return R.ok(xiyoAiConfigService.testConnection(bo));
    }

}

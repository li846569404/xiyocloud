package org.dromara.xiye.service;

import org.dromara.xiye.domain.bo.AiConfigBo;
import org.dromara.xiye.ai.domain.AiOcrConfig;
import org.dromara.xiye.domain.vo.AiConfigTestVo;
import org.dromara.xiye.domain.vo.AiConfigVo;

/**
 * 西野序平台 AI 接口配置服务。
 *
 * @author Xiyo
 */
public interface IXiyoAiConfigService {

    /**
     * 查询 AI 接口配置，API Key 脱敏返回。
     *
     * @return AI接口配置
     */
    AiConfigVo getConfig();

    /**
     * 查询 AI OCR 运行时配置，包含后端内部调用所需 API Key。
     *
     * @return AI OCR运行时配置
     */
    AiOcrConfig getRuntimeConfig();

    /**
     * 保存 AI 接口配置。
     *
     * @param bo 配置请求
     * @return 保存后的配置
     */
    AiConfigVo saveConfig(AiConfigBo bo);

    /**
     * 测试 AI 接口连接。
     *
     * @param bo 可选临时配置
     * @return 测试结果
     */
    AiConfigTestVo testConnection(AiConfigBo bo);

}

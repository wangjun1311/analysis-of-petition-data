package com.buganle.petition.config;

/**
 * Author:WJ
 * Date:2026/3/13 10:46
 * Description:<>
 */

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 大模型配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "llm.api")
public class LlmProperties {
    private String url;
    private String key;
    private String model;
    private Integer timeout;
}
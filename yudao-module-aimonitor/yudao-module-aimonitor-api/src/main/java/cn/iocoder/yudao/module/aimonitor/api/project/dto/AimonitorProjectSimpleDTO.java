package cn.iocoder.yudao.module.aimonitor.api.project.dto;

import lombok.Data;

/**
 * AI 监测项目精简 DTO（跨模块引用）
 */
@Data
public class AimonitorProjectSimpleDTO {

    /** 项目编号 */
    private Long id;
    /** 项目名称 */
    private String name;
    /** 品牌名 */
    private String brandName;
    /** 官网 */
    private String website;

}

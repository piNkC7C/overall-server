package cn.iocoder.yudao.module.geo.dal.dataobject.article;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** GEO 文章修改历史。租户共享。 */
@TableName("geo_article_revision")
@KeySequence("geo_article_revision_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoArticleRevisionDO extends TenantBaseDO {

    public static final String SOURCE_AI_GENERATE = "ai_generate";
    public static final String SOURCE_MANUAL = "manual";
    public static final String SOURCE_RESTORE = "restore";
    public static final String SOURCE_PUBLISH = "publish";

    @TableId
    private Long id;
    private Long articleId;
    /** 来源：ai_generate / manual / restore / publish */
    private String source;
    private String summary;
    private String content;
    private String title;
    /** 是否标注为已发布到内容库的版本 */
    private Boolean publishedToLibrary;

}

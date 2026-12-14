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

    /** AI 初稿 */
    public static final String SOURCE_AI_GENERATE = "ai_generate";
    /** 立即保存 */
    public static final String SOURCE_MANUAL = "manual";
    /** 恢复版本 */
    public static final String SOURCE_RESTORE = "restore";
    /** 历史数据可能仍存在；现行产品发布不写修改记录 */
    public static final String SOURCE_PUBLISH = "publish";

    @TableId
    private Long id;
    /** 草稿编号 */
    private Long draftId;
    /** 来源：ai_generate（AI 初稿）/ manual（立即保存）/ restore（恢复版本）；publish 仅历史 */
    private String source;
    private String summary;
    private String content;
    private String title;
    /** 是否标注为已发布到内容库的版本 */
    private Boolean publishedToLibrary;

}

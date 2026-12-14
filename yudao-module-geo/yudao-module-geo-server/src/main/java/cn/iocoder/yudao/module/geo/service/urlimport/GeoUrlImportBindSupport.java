package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

/**
 * AI 采集 result_json.import 与资产库 id 的绑定/解绑。
 * 删知识库 / 关键词库 / 标题库时清掉本租户 job 上对应指针。
 */
@Component
@Slf4j
public class GeoUrlImportBindSupport {

    @Resource
    private GeoUrlImportJobMapper jobMapper;

    public void clearKnowledgeBaseId(Long knowledgeBaseId) {
        clearImportField(knowledgeBaseId, "knowledge_base_id");
    }

    public void clearKeywordLibraryId(Long keywordLibraryId) {
        clearImportField(keywordLibraryId, "keyword_library_id");
    }

    public void clearTitleLibraryId(Long titleLibraryId) {
        clearImportField(titleLibraryId, "title_library_id");
    }

    private void clearImportField(Long assetId, String field) {
        if (assetId == null || jobMapper == null) {
            return;
        }
        // 租户插件已裁切：仅扫本租户有 result_json 的 job
        List<GeoUrlImportJobDO> jobs = jobMapper.selectList(new LambdaQueryWrapper<GeoUrlImportJobDO>()
                .isNotNull(GeoUrlImportJobDO::getResultJson)
                .ne(GeoUrlImportJobDO::getResultJson, ""));
        for (GeoUrlImportJobDO job : jobs) {
            mutateImport(job, imp -> {
                Long bound = imp.getLong(field);
                if (assetId.equals(bound)) {
                    imp.set(field, null);
                }
            });
        }
    }

    private void mutateImport(GeoUrlImportJobDO job, Consumer<JSONObject> mutator) {
        if (job == null || StrUtil.isBlank(job.getResultJson())) {
            return;
        }
        try {
            JSONObject result = JSONUtil.parseObj(job.getResultJson());
            JSONObject imp = result.getJSONObject("import");
            if (imp == null) {
                return;
            }
            String before = imp.toString();
            mutator.accept(imp);
            if (before.equals(imp.toString())) {
                return;
            }
            result.set("import", imp);
            GeoUrlImportJobDO patch = new GeoUrlImportJobDO();
            patch.setId(job.getId());
            patch.setResultJson(result.toString());
            jobMapper.updateById(patch);
        } catch (Exception ex) {
            log.warn("[GeoUrlImportBindSupport] clear bind failed jobId={}", job.getId(), ex);
        }
    }

}

package cn.iocoder.yudao.module.assistant.controller.admin.conversation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - AI 助手对话游标分页 Response VO")
@Data
public class AssistantConversationCursorRespVO {

    @Schema(description = "本页对话列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<AssistantConversationRespVO> list;

    @Schema(description = "是否还有下一页", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean hasMore;

}

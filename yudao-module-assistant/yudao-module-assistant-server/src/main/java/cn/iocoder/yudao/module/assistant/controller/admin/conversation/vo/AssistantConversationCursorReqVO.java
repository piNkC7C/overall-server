package cn.iocoder.yudao.module.assistant.controller.admin.conversation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - AI 助手对话游标分页 Request VO")
@Data
public class AssistantConversationCursorReqVO {

    @Schema(description = "上一页最后一条的编号；首屏不传", example = "1024")
    private Long cursorId;

    @Schema(description = "上一页最后一条的更新时间；与 cursorId 成对")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime cursorUpdateTime;

    @Schema(description = "每页条数", example = "20")
    @Min(1)
    @Max(50)
    private Integer pageSize = 20;

}

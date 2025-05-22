package com.equipment.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务状态枚举
 *
 * @author may
 */
@Getter
@AllArgsConstructor
public enum HandlerEnum {

    /**
     * 申请人
     */
    APPLICATION("handler1"),
    /**
     * 审核人
     */
    AUDITOR("handler2"),
    /**
     * 传参historySchemeId
     */
    HISTORY_SCHEME_ID("historySchemeId"),


    ;
    private final String code;
}


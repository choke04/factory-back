package com.equipment.qywx.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum QYWXParams {
    /**
     * corpId
     */
    CORP_ID("ww0842dadc70b3b29b"),
    /**
     * agentId
     */
    AGENT_ID("1000015"),
    /**
     * redirectUri
     */
    REDIRECT_URI("http://admin.kj-hb.com:82/#/callback"),

    /**
     * secret
     */
    SECRET("h9snPbZR7LewWEJECaCjSZJCkBOtryqMPhemr_74dRg"),
    ;
    private final String key;
}

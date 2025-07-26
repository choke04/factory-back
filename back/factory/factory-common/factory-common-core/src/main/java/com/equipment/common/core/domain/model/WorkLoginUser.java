package com.equipment.common.core.domain.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serial;

/**
 * 小程序登录用户身份权限
 *
 * @author xzl
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class WorkLoginUser extends LoginUser {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * userid
     */
    private String userid;

}

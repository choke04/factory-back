package com.equipment.common.translation.core.impl;

import lombok.AllArgsConstructor;
import com.equipment.common.core.service.UserService;
import com.equipment.common.translation.annotation.TranslationType;
import com.equipment.common.translation.constant.TransConstant;
import com.equipment.common.translation.core.TranslationInterface;

/**
 * 用户名称翻译实现
 *
 * @author xzl
 */
@AllArgsConstructor
@TranslationType(type = TransConstant.USER_ID_TO_NICKNAME)
public class NicknameTranslationImpl implements TranslationInterface<String> {

    private final UserService userService;

    @Override
    public String translation(Object key, String other) {
        if (key instanceof Long id) {
            return userService.selectNicknameByIds(id.toString());
        } else if (key instanceof String ids) {
            return userService.selectNicknameByIds(ids);
        }
        return null;
    }
}

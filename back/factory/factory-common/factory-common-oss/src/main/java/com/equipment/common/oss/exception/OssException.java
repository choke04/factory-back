package com.equipment.common.oss.exception;

import java.io.Serial;

/**
 * OSS异常类
 *
 * @author xzl
 */
public class OssException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public OssException(String msg) {
        super(msg);
    }

}

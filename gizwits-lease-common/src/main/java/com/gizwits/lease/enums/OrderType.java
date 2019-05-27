package com.gizwits.lease.enums;

import io.swagger.models.auth.In;

/**
 * Description:
 * User: fuzball
 * Date: 2018-12-15 21:49:57
 */
public enum OrderType {
    SWEEP_CODE(0, "扫码换电"),
    PIN_ONLINE(1, "PIN码在线换电"),
    PIN_OFFLINE(2, "离线换电"),
    SWEEP_CODE_BORROW(3,"扫码借电"),
    ;
    Integer code;
    String desc;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    OrderType(Integer code, String desc) {

        this.code = code;
        this.desc = desc;
    }

    public static OrderType get(Integer code) {
        for (OrderType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}

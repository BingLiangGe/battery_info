package com.gizwits.lease.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.enums
 * @Author: Micheal.chen
 * @CreateTime: 2018-10-10 16:19
 * @Description: ${Description}
 */
public enum TimePackageOrderFromType {

    SELFPAY(0,"自费"),
    COUPON(1,"优惠券"),
    COMPANYPAY(2,"企业代缴"),
    COUPON_MONEY(3, "抵扣券"),
    ;

    private Integer type;
    private String typeName;

    TimePackageOrderFromType(Integer code, String name) {
        this.type = code;
        this.typeName = name;
    }

    public Integer getType() {
        return type;
    }

    public String getTypeName() {
        return typeName;
    }
}

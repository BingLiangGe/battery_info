package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 月租支付来源
 */
public enum TimePackOrderFromType {
        SELF(0,"自费"),
        COUPON(1,"优惠券"),
        COMPANY(2,"企业代缴"),
        BLOCKED(5,"冻结月卡返卷"),

        ;
        TimePackOrderFromType(Integer code, String name){
            this.code = code;
            this.name = name;
        }
        Integer code;
        String name;

        private static Map<Integer, String> codeToName;

        static {
            codeToName = Arrays.stream(TimePackOrderFromType.values()).collect(Collectors.toMap(item -> item.code, item -> item.name));
        }
        public static String getName(Integer code) {
            return codeToName.get(code);
        }

        public Integer getCode() {
            return code;
        }

        public void setCode(Integer code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public static TimePackOrderFromType getPayType(int code) {
            for (TimePackOrderFromType type : TimePackOrderFromType.values()) {
                if (type.getCode() == code)
                    return type;
            }
            return null;
        }

        public static Map enumToMap() {
            TimePackOrderFromType[] payTypes = TimePackOrderFromType.class.getEnumConstants();
            Map payMap = new HashedMap();
            for (TimePackOrderFromType payType: payTypes){
                payMap.put(payType.getCode(),payType.getName());
            }
            return payMap;
        }

    }
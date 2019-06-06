package com.gizwits.lease.battery_log.dto;

import lombok.Data;

import java.util.Date;
import java.util.Objects;

/**
 * 错误内容封装
 *
 * @author fuzball
 * @since 2019-05-26
 */
@Data
public class Errordto {
    /**
     * 是否满足
     */
    private boolean result;
    /**
     * 错误描述
     */
    private String errDesc;
    /**
     * 预警数值
     */
    private String reportNumber;


    public Errordto(boolean result, String reportNumber, String errDesc) {
        this.result = result;
        if(Objects.isNull(reportNumber)){
            this.reportNumber = "0";
        }else{
            this.reportNumber = reportNumber;
        }
        this.errDesc = errDesc;
    }
}
package com.gizwits.lease.battery_log.dto;

import lombok.Data;

import java.util.Date;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: BatteryNameDto
 * Author:   fuzball
 * Date:     2019/5/26 23:05
 * Description: ${DESCRIPTION}
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
@Data
public class BatteryNameDto {

    private String tbname;
    /**
     * 分表日志id
     */
    private Long logid;
    /**
     * 时间戳
     */
    private Integer ts;
    private String cs;
    /**
     * 单元仓
     */
    private String idx;
    /**
     * 电池条码
     */
    private String sn;

    private Integer cell_voltage_1;

    private Integer cell_voltage_2;

    private Integer cell_voltage_3;

    private Integer cell_voltage_4;

    private Integer cell_voltage_5;

    private Integer cell_voltage_6;

    private Integer cell_voltage_7;

    private Integer cell_voltage_8;

    private Integer cell_voltage_9;

    private Integer cell_voltage_10;

    private Integer cell_voltage_11;

    private Integer cell_voltage_12;

    private Integer cell_voltage_13;

    private Integer cell_voltage_14;

    private Integer cell_voltage_15;

    private Integer min_cell_voltage;

    private Integer max_cell_voltage;

    private Integer cell_voltage_diff;
    /**
     * 电量
     */
    private Integer soc;
    /**
     * 健康度
     */
    private Integer soh;
    private Date tm;

    private Integer pre_dsg_temp;

    private Integer remaining_capacity;

    private Integer max_pack_temperature;

    private Integer min_pack_temperature;

    private Integer dis_charge_inf;

    private Integer ocv_diff;

    private Double added_mwatt;

    private Integer firmware_version;

    private Integer fully_charged_capacity;

    private Integer mos_temp;

    private Integer cell_temp_1;

    private Integer cell_temp_2;

    private Integer cell_temp_diff;

    private Integer max_dsg_current;

    private Integer added_cap;
    private String model;

    private Integer maxinum_charge_current;

    private Integer bms_error_status;

    private Integer pack_voltage;

    private Integer cycle_count;

    private Integer pack_current;

    private Integer max_chg_current;
}

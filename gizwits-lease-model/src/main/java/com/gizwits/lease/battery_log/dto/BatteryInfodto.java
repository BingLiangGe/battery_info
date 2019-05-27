package com.gizwits.lease.battery_log.dto;

import com.sun.istack.internal.Nullable;
import lombok.Data;

import java.util.Date;

/**
 *
 * @author fuzball
 * @since 2019-05-26
 */
@Data
public class BatteryInfodto {
    /**
     * 是否告警  默认为0  告警为1
     */
    private Integer warning;
	/**
	 * 分表日志id
	 */
	private Long logid;
	/**
	 * 电池条码
	 */
	private String sn;
	private String model;
	private String cell_number;
	private Integer chuanshu;
	private String cus_number;
	private String cus_fullname;
	private Double rated_cap;
	/**
	 * 增加的容量(这里指的是该电池累计增加的容量总和)
	 */
	private Double added_cap;
	/**
	 * 增加的运流量(这里指的是该电池累计增加的运流量总和)
	 */
	private Double added_mwatt;

	private Integer remaining_life;
	/**
	 * 时间戳
	 */
	private Long ts;
	private String cs;
	/**
	 * 单元仓
	 */
	private Integer idx;
	private Integer data_version;
	private Integer firmware_version;
	private Integer bms_error_status;
	private Integer pack_voltage;
	private Integer pack_current;
	/**
	 * 电量
	 */
	private Integer soc;
	/**
	 * 健康度
	 */
	private Integer soh;
	private Integer remaining_capacity;
	private Integer fully_charged_capacity;
	private Integer cycle_count;

	private Integer cell_temp_1;
	private Integer cell_temp_2;
	private Integer cell_temp_diff;

	private Integer mos_temp;

	private Integer pre_dsg_temp;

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
	private Integer cell_voltage_16;
	private Integer cell_voltage_17;
	private Integer cell_voltage_18;
	private Integer cell_voltage_19;
	private Integer cell_voltage_20;
	private Integer cell_voltage_diff;

	private Integer ocv_diff;

	private Integer maxinum_charge_current;

	private Integer dis_charge_inf;

	private Integer max_dsg_current;

	private Integer max_chg_current;

	private Integer max_cell_voltage;

	private Integer min_cell_voltage;

	private Integer max_pack_temperature;

	private Integer min_pack_temperature;

	private Integer total_charged_capacity;

	private String dtm_idxx;

	private Integer dtm_temperature;

	private Integer dtm_light_level;

	private Integer created_at;
}
package com.gizwits.lease.battery_log.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author fuzball
 * @since 2019-05-26
 */
@Data
public class BatteryLogbackdto {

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

	private Integer cellVoltage1;

	private Integer cellVoltage2;

	private Integer cellVoltage3;

	private Integer cellVoltage4;

	private Integer cellVoltage5;

	private Integer cellVoltage6;

	private Integer cellVoltage7;

	private Integer cellVoltage8;

	private Integer cellVoltage9;

	private Integer cellVoltage10;

	private Integer cellVoltage11;

	private Integer cellVoltage12;

	private Integer cellVoltage13;

	private Integer cellVoltage14;

	private Integer cellVoltage15;

	private Integer minCellVoltage;

	private Integer maxCellVoltage;

	private Integer cellVoltageDiff;
	/**
	 * 电量
	 */
	private Integer soc;
	/**
	 * 健康度
	 */
	private Integer soh;
	private Date tm;

	private Integer preDsgTemp;

	private Integer remainingCapacity;

	private Integer maxPackTemperature;

	private Integer minPackTemperature;

	private Integer disChargeInf;

	private Integer ocvDiff;

	private Double addedMwatt;

	private Integer firmwareVersion;

	private Integer fullyChargedCapacity;

	private Integer mosTemp;

	private Integer cellTemp1;

	private Integer cellTemp2;

	private Integer cellTempDiff;

	private Integer maxDsgCurrent;

	private Integer addedCap;
	private String model;

	private Integer maxinumChargeCurrent;

	private Integer bmsErrorStatus;

	private Integer packVoltage;

	private Integer cycleCount;

	private Integer packCurrent;

	private Integer maxChgCurrent;

}

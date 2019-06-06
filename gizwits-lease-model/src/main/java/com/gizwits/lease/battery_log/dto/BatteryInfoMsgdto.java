package com.gizwits.lease.battery_log.dto;

import lombok.Data;

import java.util.Date;

/**
 *
 * @author fuzball
 * @since 2019-05-26
 */
@Data
public class BatteryInfoMsgdto {
	/**
	 * 预警名称
	 */
	private String warningName;
	/**
	 * 预警类型，内置：1.硬件故障、2.软件故障
	 */
	private Integer warningType;
	/**
	 * 错误码
	 */
	private Integer errCode;
	/**
	 * 创建时间，预警时间
	 */
	private Date ctime;
	/**
	 * 上报数值
	 */
	private Double reportNumber;
	/**
	 * 预警级别，内置：1.常规、2.低风险、3.高风险、4.事故
	 */
	private Integer level;
	/**
	 * 电池设备条码
	 */
	private String sn;

	/**
	 * 电池Mac地址
	 */
	private String batteryMac;
	/**
	 * 柜子Mac
	 */
	private String cabinetMac;
	/**
	 * 柜子单元仓
	 */
	private String cabinetIdx;

	/**
	 * 故障原因
	 */
	private String causes;
	/**
	 * 电池或者柜子详细设备日志信息
	 */
	private Object BatteryInfo;
}
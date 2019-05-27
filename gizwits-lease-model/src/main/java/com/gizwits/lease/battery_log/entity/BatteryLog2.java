package com.gizwits.lease.battery_log.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author fuzball
 * @since 2019-05-27
 */
@TableName("battery_log_2")
public class BatteryLog2 extends Model<BatteryLog2> {

    private static final long serialVersionUID = 1L;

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
	@TableField("cell_voltage_1")
	private Integer cellVoltage1;
	@TableField("cell_voltage_2")
	private Integer cellVoltage2;
	@TableField("cell_voltage_3")
	private Integer cellVoltage3;
	@TableField("cell_voltage_4")
	private Integer cellVoltage4;
	@TableField("cell_voltage_5")
	private Integer cellVoltage5;
	@TableField("cell_voltage_6")
	private Integer cellVoltage6;
	@TableField("cell_voltage_7")
	private Integer cellVoltage7;
	@TableField("cell_voltage_8")
	private Integer cellVoltage8;
	@TableField("cell_voltage_9")
	private Integer cellVoltage9;
	@TableField("cell_voltage_10")
	private Integer cellVoltage10;
	@TableField("cell_voltage_11")
	private Integer cellVoltage11;
	@TableField("cell_voltage_12")
	private Integer cellVoltage12;
	@TableField("cell_voltage_13")
	private Integer cellVoltage13;
	@TableField("cell_voltage_14")
	private Integer cellVoltage14;
	@TableField("cell_voltage_15")
	private Integer cellVoltage15;
	@TableField("min_cell_voltage")
	private Integer minCellVoltage;
	@TableField("max_cell_voltage")
	private Integer maxCellVoltage;
	@TableField("cell_voltage_diff")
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
	@TableField("pre_dsg_temp")
	private Integer preDsgTemp;
	@TableField("remaining_capacity")
	private Integer remainingCapacity;
	@TableField("max_pack_temperature")
	private Integer maxPackTemperature;
	@TableField("min_pack_temperature")
	private Integer minPackTemperature;
	@TableField("dis_charge_inf")
	private Integer disChargeInf;
	@TableField("ocv_diff")
	private Integer ocvDiff;
	@TableField("added_mwatt")
	private Double addedMwatt;
	@TableField("firmware_version")
	private Integer firmwareVersion;
	@TableField("fully_charged_capacity")
	private Integer fullyChargedCapacity;
	@TableField("mos_temp")
	private Integer mosTemp;
	@TableField("cell_temp_1")
	private Integer cellTemp1;
	@TableField("cell_temp_2")
	private Integer cellTemp2;
	@TableField("cell_temp_diff")
	private Integer cellTempDiff;
	@TableField("max_dsg_current")
	private Integer maxDsgCurrent;
	@TableField("added_cap")
	private Integer addedCap;
	private String model;
	@TableField("maxinum_charge_current")
	private Integer maxinumChargeCurrent;
	@TableField("bms_error_status")
	private Integer bmsErrorStatus;
	@TableField("pack_voltage")
	private Integer packVoltage;
	@TableField("cycle_count")
	private Integer cycleCount;
	@TableField("pack_current")
	private Integer packCurrent;
	@TableField("max_chg_current")
	private Integer maxChgCurrent;


	public Long getLogid() {
		return logid;
	}

	public void setLogid(Long logid) {
		this.logid = logid;
	}

	public Integer getTs() {
		return ts;
	}

	public void setTs(Integer ts) {
		this.ts = ts;
	}

	public String getCs() {
		return cs;
	}

	public void setCs(String cs) {
		this.cs = cs;
	}

	public String getIdx() {
		return idx;
	}

	public void setIdx(String idx) {
		this.idx = idx;
	}

	public String getSn() {
		return sn;
	}

	public void setSn(String sn) {
		this.sn = sn;
	}

	public Integer getCellVoltage1() {
		return cellVoltage1;
	}

	public void setCellVoltage1(Integer cellVoltage1) {
		this.cellVoltage1 = cellVoltage1;
	}

	public Integer getCellVoltage2() {
		return cellVoltage2;
	}

	public void setCellVoltage2(Integer cellVoltage2) {
		this.cellVoltage2 = cellVoltage2;
	}

	public Integer getCellVoltage3() {
		return cellVoltage3;
	}

	public void setCellVoltage3(Integer cellVoltage3) {
		this.cellVoltage3 = cellVoltage3;
	}

	public Integer getCellVoltage4() {
		return cellVoltage4;
	}

	public void setCellVoltage4(Integer cellVoltage4) {
		this.cellVoltage4 = cellVoltage4;
	}

	public Integer getCellVoltage5() {
		return cellVoltage5;
	}

	public void setCellVoltage5(Integer cellVoltage5) {
		this.cellVoltage5 = cellVoltage5;
	}

	public Integer getCellVoltage6() {
		return cellVoltage6;
	}

	public void setCellVoltage6(Integer cellVoltage6) {
		this.cellVoltage6 = cellVoltage6;
	}

	public Integer getCellVoltage7() {
		return cellVoltage7;
	}

	public void setCellVoltage7(Integer cellVoltage7) {
		this.cellVoltage7 = cellVoltage7;
	}

	public Integer getCellVoltage8() {
		return cellVoltage8;
	}

	public void setCellVoltage8(Integer cellVoltage8) {
		this.cellVoltage8 = cellVoltage8;
	}

	public Integer getCellVoltage9() {
		return cellVoltage9;
	}

	public void setCellVoltage9(Integer cellVoltage9) {
		this.cellVoltage9 = cellVoltage9;
	}

	public Integer getCellVoltage10() {
		return cellVoltage10;
	}

	public void setCellVoltage10(Integer cellVoltage10) {
		this.cellVoltage10 = cellVoltage10;
	}

	public Integer getCellVoltage11() {
		return cellVoltage11;
	}

	public void setCellVoltage11(Integer cellVoltage11) {
		this.cellVoltage11 = cellVoltage11;
	}

	public Integer getCellVoltage12() {
		return cellVoltage12;
	}

	public void setCellVoltage12(Integer cellVoltage12) {
		this.cellVoltage12 = cellVoltage12;
	}

	public Integer getCellVoltage13() {
		return cellVoltage13;
	}

	public void setCellVoltage13(Integer cellVoltage13) {
		this.cellVoltage13 = cellVoltage13;
	}

	public Integer getCellVoltage14() {
		return cellVoltage14;
	}

	public void setCellVoltage14(Integer cellVoltage14) {
		this.cellVoltage14 = cellVoltage14;
	}

	public Integer getCellVoltage15() {
		return cellVoltage15;
	}

	public void setCellVoltage15(Integer cellVoltage15) {
		this.cellVoltage15 = cellVoltage15;
	}

	public Integer getMinCellVoltage() {
		return minCellVoltage;
	}

	public void setMinCellVoltage(Integer minCellVoltage) {
		this.minCellVoltage = minCellVoltage;
	}

	public Integer getMaxCellVoltage() {
		return maxCellVoltage;
	}

	public void setMaxCellVoltage(Integer maxCellVoltage) {
		this.maxCellVoltage = maxCellVoltage;
	}

	public Integer getCellVoltageDiff() {
		return cellVoltageDiff;
	}

	public void setCellVoltageDiff(Integer cellVoltageDiff) {
		this.cellVoltageDiff = cellVoltageDiff;
	}

	public Integer getSoc() {
		return soc;
	}

	public void setSoc(Integer soc) {
		this.soc = soc;
	}

	public Integer getSoh() {
		return soh;
	}

	public void setSoh(Integer soh) {
		this.soh = soh;
	}

	public Date getTm() {
		return tm;
	}

	public void setTm(Date tm) {
		this.tm = tm;
	}

	public Integer getPreDsgTemp() {
		return preDsgTemp;
	}

	public void setPreDsgTemp(Integer preDsgTemp) {
		this.preDsgTemp = preDsgTemp;
	}

	public Integer getRemainingCapacity() {
		return remainingCapacity;
	}

	public void setRemainingCapacity(Integer remainingCapacity) {
		this.remainingCapacity = remainingCapacity;
	}

	public Integer getMaxPackTemperature() {
		return maxPackTemperature;
	}

	public void setMaxPackTemperature(Integer maxPackTemperature) {
		this.maxPackTemperature = maxPackTemperature;
	}

	public Integer getMinPackTemperature() {
		return minPackTemperature;
	}

	public void setMinPackTemperature(Integer minPackTemperature) {
		this.minPackTemperature = minPackTemperature;
	}

	public Integer getDisChargeInf() {
		return disChargeInf;
	}

	public void setDisChargeInf(Integer disChargeInf) {
		this.disChargeInf = disChargeInf;
	}

	public Integer getOcvDiff() {
		return ocvDiff;
	}

	public void setOcvDiff(Integer ocvDiff) {
		this.ocvDiff = ocvDiff;
	}

	public Double getAddedMwatt() {
		return addedMwatt;
	}

	public void setAddedMwatt(Double addedMwatt) {
		this.addedMwatt = addedMwatt;
	}

	public Integer getFirmwareVersion() {
		return firmwareVersion;
	}

	public void setFirmwareVersion(Integer firmwareVersion) {
		this.firmwareVersion = firmwareVersion;
	}

	public Integer getFullyChargedCapacity() {
		return fullyChargedCapacity;
	}

	public void setFullyChargedCapacity(Integer fullyChargedCapacity) {
		this.fullyChargedCapacity = fullyChargedCapacity;
	}

	public Integer getMosTemp() {
		return mosTemp;
	}

	public void setMosTemp(Integer mosTemp) {
		this.mosTemp = mosTemp;
	}

	public Integer getCellTemp1() {
		return cellTemp1;
	}

	public void setCellTemp1(Integer cellTemp1) {
		this.cellTemp1 = cellTemp1;
	}

	public Integer getCellTemp2() {
		return cellTemp2;
	}

	public void setCellTemp2(Integer cellTemp2) {
		this.cellTemp2 = cellTemp2;
	}

	public Integer getCellTempDiff() {
		return cellTempDiff;
	}

	public void setCellTempDiff(Integer cellTempDiff) {
		this.cellTempDiff = cellTempDiff;
	}

	public Integer getMaxDsgCurrent() {
		return maxDsgCurrent;
	}

	public void setMaxDsgCurrent(Integer maxDsgCurrent) {
		this.maxDsgCurrent = maxDsgCurrent;
	}

	public Integer getAddedCap() {
		return addedCap;
	}

	public void setAddedCap(Integer addedCap) {
		this.addedCap = addedCap;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public Integer getMaxinumChargeCurrent() {
		return maxinumChargeCurrent;
	}

	public void setMaxinumChargeCurrent(Integer maxinumChargeCurrent) {
		this.maxinumChargeCurrent = maxinumChargeCurrent;
	}

	public Integer getBmsErrorStatus() {
		return bmsErrorStatus;
	}

	public void setBmsErrorStatus(Integer bmsErrorStatus) {
		this.bmsErrorStatus = bmsErrorStatus;
	}

	public Integer getPackVoltage() {
		return packVoltage;
	}

	public void setPackVoltage(Integer packVoltage) {
		this.packVoltage = packVoltage;
	}

	public Integer getCycleCount() {
		return cycleCount;
	}

	public void setCycleCount(Integer cycleCount) {
		this.cycleCount = cycleCount;
	}

	public Integer getPackCurrent() {
		return packCurrent;
	}

	public void setPackCurrent(Integer packCurrent) {
		this.packCurrent = packCurrent;
	}

	public Integer getMaxChgCurrent() {
		return maxChgCurrent;
	}

	public void setMaxChgCurrent(Integer maxChgCurrent) {
		this.maxChgCurrent = maxChgCurrent;
	}

	@Override
	protected Serializable pkVal() {
		return this.logid;
	}

}

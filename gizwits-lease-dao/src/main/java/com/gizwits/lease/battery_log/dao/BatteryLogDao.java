package com.gizwits.lease.battery_log.dao;

import com.gizwits.lease.battery_log.dto.BatteryLogdto;
import com.gizwits.lease.battery_log.dto.BatteryNameDto;
import com.gizwits.lease.battery_log.entity.BatteryLog;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-05-27
 */
public interface BatteryLogDao extends BaseMapper<BatteryLog> {

    void insertLog(
            @Param("tid") Integer tid,
            @Param("log") BatteryLogdto dto
    );


    void insertLogDIY(@Param("tid") Integer tid,@Param("blog") BatteryLogdto batteryLog);
//    void insertLogDIY(
//            @Param("tbname") String tbname,
//            @Param("logid") long logid
            /*@Param("ts") Integer ts,
            @Param("cs") Integer cs,
            @Param("idx") String idx,
            @Param("sn") String sn,
            @Param("cell_voltage_1") Integer cellVoltage1,
            @Param("cell_voltage_2") Integer cellVoltage2,
            @Param("cell_voltage_3") Integer cellVoltage3,
            @Param("cell_voltage_4") Integer cellVoltage4,
            @Param("cell_voltage_5") Integer cellVoltage5,
            @Param("cell_voltage_6") Integer cellVoltage6,
            @Param("cell_voltage_7") Integer cellVoltage7,
            @Param("cell_voltage_8") Integer cellVoltage8,
            @Param("cell_voltage_9") Integer cellVoltage9,
            @Param("cell_voltage_10") Integer cellVoltage10,
            @Param("cell_voltage_11") Integer cellVoltage11,
            @Param("cell_voltage_12") Integer cellVoltage12,
            @Param("cell_voltage_13") Integer cellVoltage13,
            @Param("cell_voltage_14") Integer cellVoltage14,
            @Param("cell_voltage_15") Integer cellVoltage15,
            @Param("min_cell_voltage") Integer minCellVoltage,
            @Param("max_cell_voltage") Integer maxCellVoltage,
            @Param("cell_voltage_diff") Integer cellVoltageDiff,
            @Param("soc") Integer soc,
            @Param("soh") Integer soh,
            @Param("tm") Date tm,
            @Param("pre_dsg_temp") Integer preDsgTemp,
            @Param("remaining_capacity") Integer remainingCapacity,
            @Param("max_pack_temperature") Integer maxPackTemperature,
            @Param("min_pack_temperature") Integer minPackTemperature,
            @Param("dis_charge_inf") Integer disChargeInf,
            @Param("ocv_diff") Integer ocvDiff,
            @Param("added_mwatt") Double addedMwatt,
            @Param("firmware_version") Integer firmwareVersion,
            @Param("fully_charged_capacity") Integer fullyChargedCapacity,
            @Param("mos_temp") Integer mosTemp,
            @Param("cell_temp_1") Integer cellTemp1,
            @Param("cell_temp_2") Integer cellTemp2,
            @Param("cell_temp_diff") Integer cellTempDiff,
            @Param("max_dsg_current") Integer maxDsgCurrent,
            @Param("added_cap") Integer addedCap,
            @Param("model") String model,
            @Param("maxinum_charge_current") Integer maxinumChargeCurrent,
            @Param("bms_error_status") Integer bmsErrorStatus,
            @Param("pack_voltage") Integer packVoltage,
            @Param("cycle_count") Integer cycleCount,
            @Param("pack_current") Integer packCurrent,
            @Param("max_chg_current") Integer maxChgCurrent*/
//    );
}
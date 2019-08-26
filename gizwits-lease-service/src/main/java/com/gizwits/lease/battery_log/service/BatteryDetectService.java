package com.gizwits.lease.battery_log.service;


import com.gizwits.lease.battery_log.dto.BatteryParamsDto;
import com.gizwits.lease.battery_log.dto.Errordto;
import com.gizwits.lease.battery_log.entity.WarningEarlyConfig;

public interface BatteryDetectService {

    //1. 电池进水
    Errordto check_error_WATERED(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);

    //2.电池温度判断
    Errordto check_error_CELL_TEMP(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);
    //2、压差
    Errordto check_error_CELL_VOLTAGE_DIFF(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);
    //2. 电池放电过度
    Errordto check_error_BATTERY_DISCHARGE_ABNORMAL(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);
    //3. BMS硬件错误
    Errordto check_error_BMS(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);
    //3-1. BMS硬件错误 放电mos错误
    Errordto check_error_BMS_Fang(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);
    //3-2. BMS硬件错误，充电mos错误
    Errordto check_error_BMS_Chong(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);

    //4-pre:  单独检测是否有充电MOS管错误(给 【check_error_LINE_B:记录排线不良】 提供条件)
    Errordto check_MOS_Error(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);

    //4. 记录排线不良
    Errordto check_error_LINE_B(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);
    //3-1.记录排线不良(第2种情况)
    //曾出现过"电池电芯不良"故障，且故障电芯为第一串或最高串,且"电池电芯不良"故障之后，
    //故障串电芯电压恢复过正常,则说明此电池实为排线不良，而非"电池电芯不良"
    //解决方法：这里不方便做处理，通过cron定时任务去处理。

    //5. 在线排线不良
    Errordto check_error_LINE_A(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);

    //6. 电池电芯不良
    Errordto check_error_BATTERY_CELL_A(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);

    //7. 电池耗电过度
    Errordto check_error_BATTERY_LOST(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);

    //8. 电芯不均衡
    Errordto check_error_BATTERY_BALANCE(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);

    //9. 电容比例判断
    Errordto check_error_ratedCap(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig);
}

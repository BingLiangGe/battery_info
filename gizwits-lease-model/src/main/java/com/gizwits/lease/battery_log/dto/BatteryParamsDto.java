package com.gizwits.lease.battery_log.dto;

import lombok.Data;

import java.util.List;

@Data
public class BatteryParamsDto {

    private Integer ts;                 // 检测时间戳，由客户端传入
    private String sn;

    //cell_voltage_list是app传过来的一个电芯电压字符串,
    //这个字符串传递值之后，要马上setOcv_list
    private String cell_voltage_list;
    //根据cell_voltage_list计算ocv_list值并set.
    private List<Integer> ocv_list;          // OCV List

    private String bms_error_status;    // 这里传16进制字符串
    private Integer env_humidity;       // 环境湿度
    private Integer max_cell_voltage;   // 最大电压

    private Integer pack_voltage; //电池包电压(单位毫伏)
    private Integer soc;//电量

    private Integer user; //app用户id

    private Integer chuanshu;// 电芯串数

    private Integer cycle_count;  //循环次数（如果有），用来计算保修级别

    private Integer cell_temp_1;//电芯#1
    private Integer cell_temp_2;//电芯#1
    private Integer cell_temp_diff;//电芯温度差

    private Integer mos_temp;//mos管温度

    private Integer cell_voltage_diff;//电芯压差
}

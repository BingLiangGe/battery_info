package com.gizwits.lease.battery_log.service.impl;

import com.gizwits.lease.battery_log.dto.BatteryParamsDto;
import com.gizwits.lease.battery_log.dto.Errordto;
import com.gizwits.lease.battery_log.entity.WarningEarlyConfig;
import com.gizwits.lease.battery_log.service.BatteryDetectService;
import com.gizwits.lease.util.CommonUtil;
import com.gizwits.lease.util.TransformUtil;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service(value = "BatteryDetectService")
public class BatteryDetectServiceImpl implements BatteryDetectService {

    private static Logger logger = LoggerFactory.getLogger(BatteryDetectServiceImpl.class);
    private Gson gson = new Gson();

    //1. 电池进水
    @Override
    public Errordto check_error_WATERED(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        //判断标准参考
        Integer SPEC_ENV_HUMIDITY = 70;       //湿度大于百分比
        Integer env_humidity = 0;//初始默认上报数值
        boolean result = false;
        if (batteryParamsDto.getEnv_humidity() != null) {
            env_humidity = batteryParamsDto.getEnv_humidity();
            if (env_humidity > SPEC_ENV_HUMIDITY) {
                result = true;
            }
        }
        return new Errordto(result, env_humidity.toString(), "电池进水");
    }

    //2. 电池温度判断
    @Override
    public Errordto check_error_CELL_TEMP(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        //logger.info("检查电池温度");
        //判断标准参考
        Integer SPEC_ENV_HUMIDITY = 55;       //温度度大于数值
        Integer env_humidity = 0;//初始默认上报数值
        if (!CommonUtil.isNullOrEmpty(earlyConfig)) {
            SPEC_ENV_HUMIDITY = earlyConfig.getNumber().intValue();
        }
        boolean result = false;
        if (Objects.nonNull(batteryParamsDto.getCell_temp_1()) && Objects.nonNull(batteryParamsDto.getCell_temp_2())) {
            env_humidity = batteryParamsDto.getCell_temp_1();
            if (batteryParamsDto.getCell_temp_1().equals(batteryParamsDto.getCell_temp_2())) {
                env_humidity = batteryParamsDto.getCell_temp_1();
            } else if (batteryParamsDto.getCell_temp_1() > batteryParamsDto.getCell_temp_2()) {
                env_humidity = batteryParamsDto.getCell_temp_1();
            } else {
                env_humidity = batteryParamsDto.getCell_temp_2();
            }
            if (env_humidity > SPEC_ENV_HUMIDITY) {
                result = true;
            }
        }
        return new Errordto(result, env_humidity.toString(), "电池温度过高：" + env_humidity);
    }
    //压差（实际为电池排线不良）
    @Override
    public Errordto check_error_CELL_VOLTAGE_DIFF(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        /**
         *    压差预警修正逻辑：
         *   {soc >= 95%   OR   电池包总电压 >=53.5V}  AND   {压差 > 50mV}   AND    {单节最高电压 > 4.25V}
         */
        Integer SPEC_ENV_HUMIDITY = 50;       //压差大于数值
        Integer SPEC_ENV_SOC = 95;    //电量大于95%
        Integer SPEC_ENV_PACK_VOLTAGE = 53900;       //总包电压大于53.90  53900
        Integer SPEC_ENV_MAX_CELL_VOLTAGE = 4250;    //单节最高电压
        List<Integer> cell_voltage = getCellVoltageList(batteryParamsDto);

        Integer env_humidity = 0;//初始默认上报数值
        if (!CommonUtil.isNullOrEmpty(earlyConfig)) {
            SPEC_ENV_HUMIDITY = earlyConfig.getNumber().intValue();
        }
        boolean result = false;
        if (Objects.nonNull(batteryParamsDto.getPack_voltage()) && Objects.nonNull(batteryParamsDto.getSoc())
                && Objects.nonNull(batteryParamsDto.getCell_voltage_diff()) && cell_voltage.size() > 0) {
            //计算单节电压最高
            Integer max_cell_voltage = Collections.max(cell_voltage);//取最大
            if (batteryParamsDto.getSoc() >= SPEC_ENV_SOC || batteryParamsDto.getPack_voltage() >= SPEC_ENV_PACK_VOLTAGE) {
                //soc >= 95%   OR   电池包总电压 >=53.9V
                env_humidity = batteryParamsDto.getCell_voltage_diff();
                if (env_humidity > SPEC_ENV_HUMIDITY && max_cell_voltage > SPEC_ENV_MAX_CELL_VOLTAGE) {
                    //压差 > 50mV}   AND    {单节最高电压 > 4.25V
                    Errordto errordto = check_error_BMS(batteryParamsDto,earlyConfig);
                    result = true;
                    String errBms ="";
                    if(errordto.isResult()){
                        errBms = errordto.getErrDesc();
                    }
                    return new Errordto(result, env_humidity.toString(), "电池电芯压差:" + env_humidity + "毫伏;soc:"
                            + batteryParamsDto.getSoc() + ";总包电压:" + batteryParamsDto.getPack_voltage() + ";单节最高电压:" + max_cell_voltage + "毫伏;"+errBms);
                }
            }
        }

        return new Errordto(result, env_humidity.toString(), "电池电芯压差：");
    }
    //2. 电池放电过度（电池在单元仓中，过度放电，不充电）
    @Override
    public Errordto check_error_BATTERY_DISCHARGE_ABNORMAL(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig){
        //logger.info("电池放电过度");
        boolean result = false;

        //参考标准
        Integer SPEC_MIN_CELL_VOLTAGE_LOST = 2400;//判断单节电芯电压低于2.0v
        if (!CommonUtil.isNullOrEmpty(earlyConfig)) {
            SPEC_MIN_CELL_VOLTAGE_LOST = earlyConfig.getNumber().intValue();
        }
        List<Integer> cell_voltage_array_param = getCellVoltageSingleList(batteryParamsDto,SPEC_MIN_CELL_VOLTAGE_LOST);
        Integer min_cell_voltage =0;
        if(cell_voltage_array_param.size()>2) {
            min_cell_voltage = Collections.min(cell_voltage_array_param);
            Errordto errordto = check_error_BMS(batteryParamsDto,earlyConfig);
            result = true;
            String errBms ="";
            if(errordto.isResult()){
                errBms = errordto.getErrDesc();
            }
            return new Errordto(result, min_cell_voltage.toString(), "有2节及2节以上电芯放电过度" +errBms);
        }
        return new Errordto(result, min_cell_voltage.toString(), "有2节及2节以上电芯放电过度");
    }
    //3. BMS硬件错误
    @Override
    public Errordto check_error_BMS(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        String errdesc = "BMS硬件错误";
        boolean result = false;
        if (!CommonUtil.isNullOrEmpty(batteryParamsDto.getBms_error_status())) {

            //CommonUtil.intToHex32(i)
            String status = batteryParamsDto.getBms_error_status();
            //logger.info("bms error status:" + status);
            String s_binary = TransformUtil.hexString2binaryString(CommonUtil.intToHex32(Integer.parseInt(status)));
            /*logger.info("s_binary:"+s_binary);
            logger.info("标志位:【Byte0-Bit0 保护IC出错】=>:" + s_binary.substring(31, 32));     //判断01
            logger.info("标志位:【Byte0-Bit1 电芯掉线】=>:" + s_binary.substring(30, 31));
            logger.info("标志位:【Byte0-Bit2 电芯不平衡】=>:" + s_binary.substring(29, 30));
            logger.info("标志位:【Byte0-Bit3 计量出错】=>:" + s_binary.substring(28, 29));
            logger.info("标志位:【Byte0-Bit4 记录出错】=>:" + s_binary.substring(27, 28));
            logger.info("标志位:【Byte0-Bit5 时钟出错】=>:" + s_binary.substring(26, 27));
            logger.info("标志位:【Byte0-Bit6 放电MOS损坏】=>:" + s_binary.substring(25, 26));    //判断02
            logger.info("标志位:【Byte0-Bit7 充电MOS损坏】=>:" + s_binary.substring(24, 25));    //判断03

            logger.info("标志位:【Byte1-Bit0 过充错误】=>:" + s_binary.substring(23, 24));
            logger.info("标志位:【Byte1-Bit1 初级过放】=>:" + s_binary.substring(22, 23));
            logger.info("标志位:【Byte1-Bit2 二级过放错误】=>:" + s_binary.substring(21, 22));
            logger.info("标志位:【Byte1-Bit3 初级过流】=>:" + s_binary.substring(20, 21));
            logger.info("标志位:【Byte1-Bit4 二级过流】=>:" + s_binary.substring(19, 20));
            logger.info("标志位:【Byte1-Bit5 充电过流】=>:" + s_binary.substring(18, 19));
            logger.info("标志位:【Byte1-Bit6 软启动失败】=>:" + s_binary.substring(17, 18));
            logger.info("标志位:【Byte1-Bit7 预充超时警告】=>:" + s_binary.substring(16, 17));

            logger.info("标志位:【Byte2-Bit0 MOS温度传感器故障】=>:" + s_binary.substring(15, 16));
            logger.info("标志位:【Byte2-Bit1 电芯温度传感器故障】=>:" + s_binary.substring(14, 15));
            logger.info("标志位:【Byte2-Bit2 放电过温】=>:" + s_binary.substring(13, 14));
            logger.info("标志位:【Byte2-Bit3 充电过温】=>:" + s_binary.substring(12, 13));
            logger.info("标志位:【Byte2-Bit4 放电欠温】=>:" + s_binary.substring(11, 12));
            logger.info("标志位:【Byte2-Bit5 充电欠温】=>:" + s_binary.substring(10, 11));
            logger.info("标志位:【Byte2-Bit6 放电MOS过温】=>:" + s_binary.substring(9, 10));
            logger.info("标志位:【Byte2-Bit7 充电MOS过温】=>:" + s_binary.substring(8, 9));

            logger.info("标志位:【Byte3-Bit0 软启动电路过温】=>:" + s_binary.substring(7, 8));
            logger.info("标志位:【Byte3-Bit1 Reserved】=>:" + s_binary.substring(6, 7));
            logger.info("标志位:【Byte3-Bit2 放电保险损坏】=>:" + s_binary.substring(5, 6));      //判断04
            logger.info("标志位:【Byte3-Bit3 充电保险损坏】=>:" + s_binary.substring(4, 5));      //判断05
            logger.info("标志位:【Byte3-Bit4 三级过流】=>:" + s_binary.substring(3, 4));
            logger.info("标志位:【Byte3-Bit5 四级过流】=>:" + s_binary.substring(2, 3));
            logger.info("标志位:【Byte3-Bit6 配置错误】=>:" + s_binary.substring(1, 2));
            logger.info("标志位:【Byte3-Bit7 跌落故障】=>:" + s_binary.substring(0, 1));   //判断06*/
            if (s_binary.substring(31, 32).equals("1")
                    || s_binary.substring(25, 26).equals("1")
                    || s_binary.substring(24, 25).equals("1")
                    || s_binary.substring(23, 24).equals("1")
                    || s_binary.substring(22, 23).equals("1")
                    || s_binary.substring(20, 21).equals("1")
                    || s_binary.substring(18, 19).equals("1")
                    || s_binary.substring(5, 6).equals("1")
                    || s_binary.substring(4, 5).equals("1")
                    || s_binary.substring(30, 31).equals("1")
                    || s_binary.substring(0, 1).equals("1")) {

                if (s_binary.substring(31, 32).equals("1")) {
                    logger.info("故障:保护IC出错");
                    errdesc += "[保护IC出错]";
                }
                if (s_binary.substring(30, 31).equals("1")) {
                    logger.info("故障:电芯掉线");
                    errdesc += "[电芯掉线]";
                }
                if (s_binary.substring(25, 26).equals("1")) {
                    logger.info("故障:放电MOS损坏");
                    errdesc += "[放电MOS损坏]";
                }
                if (s_binary.substring(24, 25).equals("1")) {
                    logger.info("故障:充电MOS损坏");
                    errdesc += "[充电MOS损坏]";
                }
                if (s_binary.substring(23, 24).equals("1")) {
                    logger.info("故障:过充错误");
                    errdesc += "[过充错误]";
                }
                if (s_binary.substring(22, 23).equals("1")) {
                    logger.info("故障:初级过放");
                    errdesc += "[初级过放]";
                }
                if (s_binary.substring(20, 21).equals("1")) {
                    logger.info("故障:初级过流");
                    errdesc += "[初级过流]";
                }
                if (s_binary.substring(18, 19).equals("1")) {
                    logger.info("故障:充电过流");
                    errdesc += "[充电过流]";
                }
                if (s_binary.substring(5, 6).equals("1")) {
                    logger.info("故障:放电保险损坏");
                    errdesc += "[放电保险损坏]";
                }
                if (s_binary.substring(4, 5).equals("1")) {
                    logger.info("故障:充电保险损坏");
                    errdesc += "[充电保险损坏]";
                }
                if (s_binary.substring(0, 1).equals("1")) {
                    logger.info("故障:跌落故障");
                    errdesc += "[跌落故障]";
                }
                result = true;
            }
        }
        logger.info(errdesc);
        return new Errordto(result, batteryParamsDto.getBms_error_status(), errdesc);
    }

    /**
     * 3-1. BMS硬件错误 放电mos错误
     * @param batteryParamsDto
     * @param earlyConfig
     * @return
     */
    @Override
    public Errordto check_error_BMS_Fang(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        String errdesc = "BMS硬件错误";
        boolean result = false;
        if (!CommonUtil.isNullOrEmpty(batteryParamsDto.getBms_error_status())) {

            //CommonUtil.intToHex32(i)
            String status = batteryParamsDto.getBms_error_status();
            //logger.info("bms error status:" + status);
            String s_binary = TransformUtil.hexString2binaryString(CommonUtil.intToHex32(Integer.parseInt(status)));

            if (s_binary.substring(25, 26).equals("1")) {

                if (s_binary.substring(31, 32).equals("1")) {
                    logger.info("故障:保护IC出错");
                    errdesc += "[保护IC出错]";
                }
                if (s_binary.substring(30, 31).equals("1")) {
                    logger.info("故障:电芯掉线");
                    errdesc += "[电芯掉线]";
                }
                if (s_binary.substring(25, 26).equals("1")) {
                    logger.info("故障:放电MOS损坏");
                    errdesc += "[放电MOS损坏]";
                }
                if (s_binary.substring(24, 25).equals("1")) {
                    logger.info("故障:充电MOS损坏");
                    errdesc += "[充电MOS损坏]";
                }
                if (s_binary.substring(23, 24).equals("1")) {
                    logger.info("故障:过充错误");
                    errdesc += "[过充错误]";
                }
                if (s_binary.substring(22, 23).equals("1")) {
                    logger.info("故障:初级过放");
                    errdesc += "[初级过放]";
                }
                if (s_binary.substring(20, 21).equals("1")) {
                    logger.info("故障:初级过流");
                    errdesc += "[初级过流]";
                }
                if (s_binary.substring(18, 19).equals("1")) {
                    logger.info("故障:充电过流");
                    errdesc += "[充电过流]";
                }
                if (s_binary.substring(5, 6).equals("1")) {
                    logger.info("故障:放电保险损坏");
                    errdesc += "[放电保险损坏]";
                }
                if (s_binary.substring(4, 5).equals("1")) {
                    logger.info("故障:充电保险损坏");
                    errdesc += "[充电保险损坏]";
                }
                if (s_binary.substring(0, 1).equals("1")) {
                    logger.info("故障:跌落故障");
                    errdesc += "[跌落故障]";
                }
                result = true;
            }
        }
        logger.info(errdesc);
        return new Errordto(result, batteryParamsDto.getBms_error_status(), errdesc);
    }

    /**
     * 3-2. BMS硬件错误，充电mos错误
     * @param batteryParamsDto
     * @param earlyConfig
     * @return
     */
    @Override
    public Errordto check_error_BMS_Chong(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        String errdesc = "BMS硬件错误";
        boolean result = false;
        if (!CommonUtil.isNullOrEmpty(batteryParamsDto.getBms_error_status())) {

            //CommonUtil.intToHex32(i)
            String status = batteryParamsDto.getBms_error_status();
            //logger.info("bms error status:" + status);
            String s_binary = TransformUtil.hexString2binaryString(CommonUtil.intToHex32(Integer.parseInt(status)));

            if (s_binary.substring(24, 25).equals("1")) {

                if (s_binary.substring(31, 32).equals("1")) {
                    logger.info("故障:保护IC出错");
                    errdesc += "[保护IC出错]";
                }
                if (s_binary.substring(30, 31).equals("1")) {
                    logger.info("故障:电芯掉线");
                    errdesc += "[电芯掉线]";
                }
                if (s_binary.substring(25, 26).equals("1")) {
                    logger.info("故障:放电MOS损坏");
                    errdesc += "[放电MOS损坏]";
                }
                if (s_binary.substring(24, 25).equals("1")) {
                    logger.info("故障:充电MOS损坏");
                    errdesc += "[充电MOS损坏]";
                }
                if (s_binary.substring(23, 24).equals("1")) {
                    logger.info("故障:过充错误");
                    errdesc += "[过充错误]";
                }
                if (s_binary.substring(22, 23).equals("1")) {
                    logger.info("故障:初级过放");
                    errdesc += "[初级过放]";
                }
                if (s_binary.substring(20, 21).equals("1")) {
                    logger.info("故障:初级过流");
                    errdesc += "[初级过流]";
                }
                if (s_binary.substring(18, 19).equals("1")) {
                    logger.info("故障:充电过流");
                    errdesc += "[充电过流]";
                }
                if (s_binary.substring(5, 6).equals("1")) {
                    logger.info("故障:放电保险损坏");
                    errdesc += "[放电保险损坏]";
                }
                if (s_binary.substring(4, 5).equals("1")) {
                    logger.info("故障:充电保险损坏");
                    errdesc += "[充电保险损坏]";
                }
                if (s_binary.substring(0, 1).equals("1")) {
                    logger.info("故障:跌落故障");
                    errdesc += "[跌落故障]";
                }
                result = true;
            }
        }
        logger.info(errdesc);
        return new Errordto(result, batteryParamsDto.getBms_error_status(), errdesc);
    }

    //4-pre:  单独检测是否有充电MOS管错误(给 【check_error_LINE_B:记录排线不良】 提供条件)
    @Override
    public Errordto check_MOS_Error(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        //logger.info("单独检测是否有充电MOS管错误");
        boolean result = false;
        String s_binary = null;
        if (batteryParamsDto.getBms_error_status() != null &&
                !batteryParamsDto.getBms_error_status().equals("0")) {

            String status = batteryParamsDto.getBms_error_status();
            s_binary = TransformUtil.hexString2binaryString(CommonUtil.intToHex32(Integer.parseInt(status)));

            if (s_binary != null && s_binary.length() > 25 && s_binary.substring(24, 25).equals("1")) {
                result = true;
            }
        }

        return new Errordto(result, s_binary, "单独检测是否有充电MOS管错误");
    }

    //4. 记录排线不良
    @Override
    public Errordto check_error_LINE_B(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        //logger.info("检查记录排线不良");
        //logger.info("ocv diff:"+getOCVDiff(batteryParamsDto));
        String errdesc = null;
        boolean result = false;

        //判断标准
        Integer SPEC_MAX_CELL_VOLTAGE = 4300;
        if (!CommonUtil.isNullOrEmpty(earlyConfig)) {
            SPEC_MAX_CELL_VOLTAGE = earlyConfig.getNumber().intValue();
        }
        //第1种情况
        if (batteryParamsDto.getBms_error_status() != null
                && batteryParamsDto.getMax_cell_voltage() != null) {
            Errordto errordto = check_MOS_Error(batteryParamsDto,earlyConfig);
            errdesc = errordto.getErrDesc();
            boolean mos_fail = errordto.isResult();
            //logger.info("!mos_fail:" + !mos_fail);
            if (!mos_fail && batteryParamsDto.getMax_cell_voltage() >= SPEC_MAX_CELL_VOLTAGE) {
                result = true;
                errdesc = "记录排线不良";
            }
        }

        return new Errordto(result, Objects.isNull(batteryParamsDto.getMax_cell_voltage()) ? batteryParamsDto.getBms_error_status() : batteryParamsDto.getMax_cell_voltage().toString(), errdesc);
    }

    //3-1.记录排线不良(第2种情况)
    //曾出现过"电池电芯不良"故障，且故障电芯为第一串或最高串,且"电池电芯不良"故障之后，
    //故障串电芯电压恢复过正常,则说明此电池实为排线不良，而非"电池电芯不良"
    //解决方法：这里不方便做处理，通过cron定时任务去处理。

    //5. 在线排线不良
    @Override
    public Errordto check_error_LINE_A(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        //logger.info("检查在线排线不良");
        boolean result = false;
        Integer SPEC_MARGIN_VALUE = 300;
        if (!CommonUtil.isNullOrEmpty(earlyConfig)) {
            SPEC_MARGIN_VALUE = earlyConfig.getNumber().intValue();
        }
        String reportNumber = "0";
        List<Integer> cell_voltage_array = getCellVoltageList(batteryParamsDto);
        //这里首先判断串数是否正确
        //logger.info("battery params:" + batteryParamsDto);

        if (!CommonUtil.isNullOrEmpty(batteryParamsDto.getChuanshu())) {

            if (batteryParamsDto.getChuanshu() != cell_voltage_array.size()) {
                reportNumber = String.valueOf(cell_voltage_array.size());
                result = true;
            }
        }

        //保存原始数据，因为后面要排序
        //下面这种写法是错误的!!!!!!
        //List<Integer> cell_voltage_array_temp = cell_voltage_array;
        //正确的写法是:
        List<Integer> cell_voltage_array_temp = new ArrayList<>();
        if (cell_voltage_array.size() > 0) {
            cell_voltage_array_temp.addAll(0, cell_voltage_array);

            Collections.sort(cell_voltage_array);//默认排序(从小到大)

            //去掉最低值和最高值
            cell_voltage_array.remove(0);
            cell_voltage_array.remove(cell_voltage_array.size() - 1);

            if (cell_voltage_array.size() > 0) {
                int total = 0;
                int size = 0;
                for (int i = 0; i < cell_voltage_array.size(); i++) {
                    total += cell_voltage_array.get(i);
                    size++;
                }
                Integer average = total / size;
                //logger.info("电芯平均值:" + average);
                int error_count = 0;
                for (int j = 0; j < cell_voltage_array_temp.size(); j++) {

                    if ((j + 1) < cell_voltage_array_temp.size()) {

                        //相邻两节两两对比
                        Integer ct = cell_voltage_array_temp.get(j);
                        Integer ct2 = cell_voltage_array_temp.get(j + 1);


                        if (Math.abs(ct - average) > SPEC_MARGIN_VALUE) {

                            if (ct > average && ((average - ct2) > SPEC_MARGIN_VALUE)) {
                                error_count++;
                                break;
                            }
                            if (ct < average && ((ct2 - average) > SPEC_MARGIN_VALUE)) {
                                error_count++;
                                break;
                            }
                        }
                    }
                }
                if (error_count > 0) {
                    result = true;
                    return new Errordto(result, String.valueOf(error_count), "在线排线不良");
                }

            }
        }


        return new Errordto(result, reportNumber, "在线排线不良");

    }

    //6. 电池电芯不良
    @Override
    public Errordto check_error_BATTERY_CELL_A(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        //logger.info("检查电池电芯不良");
        boolean result = false;
        String reportNumber="";
        //判断标准
        Integer SPEC_LEAST_CELL_VOLTAGE = 30;
        Integer SPEC_AVERAGE_CELL_VOLTAGE = 3000;
        Integer SPEC_MIN_CELL_VOLTAGE = 2400;//2019-6-11 从 1800 改为2400 1.8v->2.4v
        if (!CommonUtil.isNullOrEmpty(earlyConfig)) {
            //SPEC_MIN_CELL_VOLTAGE = earlyConfig.getNumber().intValue();
        }
        Integer SPEC_DETA_SOC = 15;  //2019.04.15 从9%改为15%


        //第1种情况
        List<Integer> cell_voltage_array = new ArrayList<>();
        List<Integer> cell_voltage_array_params = getCellVoltageList(batteryParamsDto);
        if (cell_voltage_array_params.size() > 0) {

            Integer err_count = 0;

            for (int i = 0; i < cell_voltage_array_params.size(); i++) {
                int ss = cell_voltage_array_params.get(i);
                if (ss > SPEC_LEAST_CELL_VOLTAGE) {
                    if (ss < SPEC_MIN_CELL_VOLTAGE) {
                        err_count++;
                    }
                    cell_voltage_array.add(ss);
                }
            }

            if (cell_voltage_array.size() > 0) {
                int total = 0;
                int size = 0;
                for (int j = 0; j < cell_voltage_array.size(); j++) {
                    int v = cell_voltage_array.get(j);
                    total += v;
                    size++;
                }
                Integer average = total / size;
                if (err_count > 0 && average > SPEC_AVERAGE_CELL_VOLTAGE) {
                    result = true;
                    logger.info("故障:电池电芯不良(第1种情况)");
                    reportNumber = average.toString();
                    return new Errordto(result, average.toString(), "电池电芯不良(第1种情况)");
                }
            }
        }

        //第2种情况
        if (!result) {
            Integer ocv_diff = getOCVDiff(batteryParamsDto);
            if (ocv_diff > SPEC_DETA_SOC) {
                result = true;
                logger.info("故障:电池电芯不良(第2种情况)");
                return new Errordto(result, ocv_diff.toString(), "电池电芯不良(第2种情况)");
            }
        }

        return new Errordto(result, reportNumber, "电池电芯不良");
    }

    //7. 电池耗电过度
    @Override
    public Errordto check_error_BATTERY_LOST(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        //logger.info("检查电池耗电过度");
        boolean result = false;

        //参考标准
        Integer SPEC_MIN_CELL_VOLTAGE_LOST = 2400;//2019-6-11 从 1800 改为2400 1.8v->2.4v
        if (!CommonUtil.isNullOrEmpty(earlyConfig)) {
            //SPEC_MIN_CELL_VOLTAGE_LOST = earlyConfig.getNumber().intValue();
        }
        List<Integer> cell_voltage_array_param = getCellVoltageList(batteryParamsDto);
        Integer min_cell_voltage =0;
        if(cell_voltage_array_param.size()>0) {
            min_cell_voltage = Collections.min(cell_voltage_array_param);

            if (min_cell_voltage > 30 && min_cell_voltage < SPEC_MIN_CELL_VOLTAGE_LOST) {
                result = true;
            }
        }
        return new Errordto(result, min_cell_voltage.toString(), "电池耗电过度");
    }

    //8. 电芯不均衡
    @Override
    public Errordto check_error_BATTERY_BALANCE(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        boolean result = false;
        //logger.info("检查电芯不均衡");
        //参考标准
        Integer SPEC_DETA_SOC_BALANCE = 13;  //2019.04.15 从5%改为13%
        if (!CommonUtil.isNullOrEmpty(earlyConfig)) {
            //SPEC_DETA_SOC_BALANCE = earlyConfig.getNumber().intValue();
        }
        Integer ocv_diff = getOCVDiff(batteryParamsDto);
        if (ocv_diff > SPEC_DETA_SOC_BALANCE) {
            result = true;
        }

        return new Errordto(result, ocv_diff.toString(), "电芯不均衡");
    }

    //9. 电容比例错误
    @Override
    public Errordto check_error_ratedCap(BatteryParamsDto batteryParamsDto, WarningEarlyConfig earlyConfig) {
        //logger.info("检查电容比例错误");
        return new Errordto(false, null, "电容比例错误");
    }

    //电芯数组
    private List<Integer> getCellVoltageList(BatteryParamsDto batteryParamsDto) {
        //logger.info("检查电芯数组");
        List<Integer> cell_voltage_array = new ArrayList<Integer>();
        if(!CommonUtil.isNullOrEmpty(batteryParamsDto.getCell_voltage_list())){
            String[] cell_voltage_list = batteryParamsDto.getCell_voltage_list().trim().split(",");
            for (String s : cell_voltage_list) {
                Integer it = Integer.parseInt(s);
                if (it > 30) {
                    cell_voltage_array.add(Integer.parseInt(s));
                }
            }
        }

        return cell_voltage_array;
    }

    /**
     * 检查过度放电
     * @param batteryParamsDto
     * @param minCell
     * @return
     */
    private List<Integer> getCellVoltageSingleList(BatteryParamsDto batteryParamsDto,Integer minCell) {
        //logger.info("检查过度放电");
        List<Integer> cell_voltage_array = new ArrayList<Integer>();
        if(!CommonUtil.isNullOrEmpty(batteryParamsDto.getCell_voltage_list())){
            String[] cell_voltage_list = batteryParamsDto.getCell_voltage_list().trim().split(",");
            for (String s : cell_voltage_list) {
                Integer it = Integer.parseInt(s);
                if (it < minCell) {
                    cell_voltage_array.add(Integer.parseInt(s));
                }
            }
        }

        return cell_voltage_array;
    }
    //获取OCV值
    private Integer getOCVValue(List<Integer> ocvList, Integer cellVoltage) {

        Integer diff_soc = 0;

        if (ocvList.size() > 0) {
            for (Integer i : ocvList) {
                if (cellVoltage < i) {
                    break;
                }
                diff_soc++;
            }
        }

        return diff_soc;
    }

    //获取ocv偏差(最终结果),这里要保证batteryParamsDto已经设置了ocv_list
    private Integer getOCVDiff(BatteryParamsDto batteryParamsDto) {

        Integer diff = 0;

        List<Integer> cellVoltageList = getCellVoltageList(batteryParamsDto);


        List<Integer> list = new ArrayList<Integer>();
        List<Integer> ocv_list = batteryParamsDto.getOcv_list();

        if (cellVoltageList.size() > 0) {
            if (ocv_list != null) {
                for (Integer v : cellVoltageList) {
                    int ov = getOCVValue(ocv_list, v);
                    list.add(ov);
                }

                if (list.size() > 0) {
                    Integer max_value = Collections.max(list);
                    Integer min_value = Collections.min(list);
                    diff = max_value - min_value;
                }
            }
        }

        return diff;


    }
}

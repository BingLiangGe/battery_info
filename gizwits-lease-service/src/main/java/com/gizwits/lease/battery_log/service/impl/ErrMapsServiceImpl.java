package com.gizwits.lease.battery_log.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.battery_log.dao.ErrMapsDao;
import com.gizwits.lease.battery_log.dto.BatteryInfoMsgdto;
import com.gizwits.lease.battery_log.dto.BatteryInfodto;
import com.gizwits.lease.battery_log.dto.BatteryParamsDto;
import com.gizwits.lease.battery_log.dto.Errordto;
import com.gizwits.lease.battery_log.entity.BatteryInfo;
import com.gizwits.lease.battery_log.entity.ErrMaps;
import com.gizwits.lease.battery_log.entity.WarningEarlyConfig;
import com.gizwits.lease.battery_log.service.BatteryDetectService;
import com.gizwits.lease.battery_log.service.ErrMapsService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.CommonUtil;
import com.gizwits.lease.util.HttpUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 注意：表中的id须预留1000作为电容测试故障
 * 999为所有故障(电池列表筛选) 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-06-04
 */
@Slf4j
@Service
public class ErrMapsServiceImpl extends ServiceImpl<ErrMapsDao, ErrMaps> implements ErrMapsService {

    @Autowired
    private BatteryDetectService batteryDetectService;
    @Autowired
    private RedisService redisService;

//    @Autowired
//    @Qualifier("cabinetBatteryWarningLogProducer")
//    private QshdKafkaProducer cabinetBatteryWarningLogProducer;

    private static Gson gson = new Gson();
    /**
     * 获取上报数据具体错误类型
     *
     * @param paramsDto
     * @return
     */

    @Override
    public BatteryInfodto getBatteryError(BatteryParamsDto paramsDto, BatteryInfodto batteryInfodto) {
        String list = "";// redisService.getBatteryErrorMap();
        List<ErrMaps> errMapsList = null;
        Integer isWarning =0;
        if (CommonUtil.isNullOrEmpty(list)) {
            //缓存到期后，重新查询并缓存
            errMapsList = selectList(new EntityWrapper<ErrMaps>().eq("banned","Y").orderBy("priority", true));
            redisService.cacheBatteryErrorMap(gson.toJson(errMapsList));
        } else {
            Type type = new TypeToken<List<ErrMaps>>() {
            }.getType();
            errMapsList = gson.fromJson(list, type);
        }
        WarningEarlyConfig warningEarlyConfig = null;
        for (ErrMaps maps : errMapsList) {
            try {
                Class cls = Class.forName(batteryDetectService.getClass().getName());
                Constructor c = cls.getConstructor();
                Object obj = c.newInstance();
                String config = redisService.getWarningEarlyCofig(maps.getFuncName());
                if (!CommonUtil.isNullOrEmpty(config)) {
                    warningEarlyConfig = gson.fromJson(config, WarningEarlyConfig.class);
                }
                Method m = cls.getMethod(maps.getFuncName(), BatteryParamsDto.class,WarningEarlyConfig.class);
                if (!CommonUtil.isNullOrEmpty(warningEarlyConfig)) {
                    Object so = m.invoke(obj, paramsDto,warningEarlyConfig);
                    Errordto errordto = gson.fromJson(gson.toJson(so), Errordto.class);
                    //log.error("error>{}", gson.toJson(errordto));
                    if (errordto.isResult()) {
                        isWarning = 1;
                        batteryInfodto.setWarning(isWarning);
                        //跳出循环
                        sendToMsgDMS(maps, batteryInfodto, errordto);
                        //break;
                    }
                }else{
                    log.error("未找到对应的预警配置：{},{}",config,maps.getFuncName());
                }

            } catch (ClassNotFoundException ex) {
                log.error("无法找到指定的类异常：" + ex.getMessage());
                break;
            } catch (NoSuchMethodException ex) {
                log.error("没有这样的方法异常：" + ex.getMessage());
                break;
            }catch (InvocationTargetException ex){
                log.error("内部未被捕获的异常：" + ex.getMessage());
                break;
            }catch (Exception ex) {
                log.error("解析电池预警异常：" + ex.getMessage());
                break;
            }
        }

        return batteryInfodto;
    }

    @Async(value = "threadPoolTaskExecutor")
    public void sendToMsgDMS(ErrMaps maps, BatteryInfodto infodto, Errordto errordto) {
        String url = redisService.getSendMsgUrl();
//        String url ="https://dms.qishilidian.com/dms/batteryWarning/warningInfoMsgBattery";
//        String url ="http://localhost:8086/dms/batteryWarning/warningInfoMsgBattery";
//        log.warn("发送告警:{},条码：{},TS:{},logId:{},err:{},msgURL:{}", maps.getErrDesc(), infodto.getSn(), infodto.getTs(),infodto.getLogid(),errordto.getErrDesc(),url);
        if(Objects.isNull(url)){
            log.error("没有推送url");
            return;
        }
        /** 封装预警内容 **/
        BatteryInfoMsgdto batteryInfoMsgdto = new BatteryInfoMsgdto();
        batteryInfoMsgdto.setParameter(maps.getFuncName());//告警名称
        batteryInfoMsgdto.setWarningType(1);//错误类型
        batteryInfoMsgdto.setErrCode(maps.getErrCode());
        batteryInfoMsgdto.setCtime(new Date(infodto.getTs() * 1000));
        if (Objects.isNull(errordto.getReportNumber())) {
            batteryInfoMsgdto.setReportNumber(0d);
        } else {
            batteryInfoMsgdto.setReportNumber(Double.valueOf(errordto.getReportNumber()));
        }
        BatteryInfo batteryInfo = this.infoDtoToBatteryInfo(infodto);
        batteryInfoMsgdto.setLevel(maps.getLevel());//故障级别
        batteryInfoMsgdto.setSn(infodto.getSn());//电池条码
        batteryInfoMsgdto.setBatteryMac(null);
        batteryInfoMsgdto.setCabinetMac(infodto.getCs());//站点Mac
        batteryInfoMsgdto.setCabinetIdx(infodto.getIdx().toString());//站点单元仓编号
        batteryInfoMsgdto.setCauses(errordto.getErrDesc());
        batteryInfoMsgdto.setBatteryInfo(batteryInfo);

        String msg = JSONObject.toJSONString(batteryInfoMsgdto);
        try {
            HttpUtils.sendPushMes(url, msg);
//            cabinetBatteryWarningLogProducer.send(JSONObject.toJSONString(batteryInfoMsgdto));
        } catch (Exception ex) {
            log.error("HTTP发送警告错误：" + ex.getMessage());
        }
    }

    public BatteryInfo infoDtoToBatteryInfo(BatteryInfodto dto) {
        BatteryInfo info = new BatteryInfo();
        info.setWarning(dto.getWarning());
        info.setLogid(dto.getLogid());
        info.setSn(dto.getSn());
        info.setModel(dto.getModel());
        info.setCellNumber(dto.getCell_number());
        info.setChuanshu(dto.getChuanshu());
        info.setCusNumber(dto.getCus_number());
        info.setCusFullname(dto.getCus_fullname());
        info.setRatedCap(dto.getRated_cap());
        info.setAddedCap(dto.getAdded_cap());
        info.setAddedMwatt(dto.getAdded_mwatt());
        info.setRemainingLife(dto.getRemaining_life());
        info.setTs(dto.getTs());
        info.setCs(dto.getCs());
        info.setIdx(dto.getIdx());
        info.setDataVersion(dto.getData_version());
        info.setFirmwareVersion(dto.getFirmware_version());
        info.setBmsErrorStatus(dto.getBms_error_status());
        info.setPackVoltage(dto.getPack_voltage());
        info.setSoc(dto.getSoc());
        info.setSoh(dto.getSoh());
        info.setRemainingCapacity(dto.getRemaining_capacity());
        info.setFullyChargedCapacity(dto.getFully_charged_capacity());
        info.setCycleCount(dto.getCycle_count());
        info.setCellTemp1(dto.getCell_temp_1());
        info.setCellTemp2(dto.getCell_temp_2());
        info.setCellTempDiff(dto.getCell_temp_diff());
        info.setMosTemp(dto.getMos_temp());
        info.setPreDsgTemp(dto.getPre_dsg_temp());
        if (Objects.nonNull(dto.getCell_voltage_1())) {
            info.setCellVoltage1(dto.getCell_voltage_1());
        }
        if (Objects.nonNull(dto.getCell_voltage_2())) {
            info.setCellVoltage2(dto.getCell_voltage_2());
        }
        if (Objects.nonNull(dto.getCell_voltage_3())) {
            info.setCellVoltage3(dto.getCell_voltage_3());
        }
        if (Objects.nonNull(dto.getCell_voltage_4())) {
            info.setCellVoltage4(dto.getCell_voltage_4());
        }
        if (Objects.nonNull(dto.getCell_voltage_5())) {
            info.setCellVoltage5(dto.getCell_voltage_5());
        }
        if (Objects.nonNull(dto.getCell_voltage_6())) {
            info.setCellVoltage6(dto.getCell_voltage_6());
        }
        if (Objects.nonNull(dto.getCell_voltage_7())) {
            info.setCellVoltage7(dto.getCell_voltage_7());
        }
        if (Objects.nonNull(dto.getCell_voltage_8())) {
            info.setCellVoltage8(dto.getCell_voltage_8());
        }
        if (Objects.nonNull(dto.getCell_voltage_9())) {
            info.setCellVoltage9(dto.getCell_voltage_9());
        }
        if (Objects.nonNull(dto.getCell_voltage_10())) {
            info.setCellVoltage10(dto.getCell_voltage_10());
        }
        if (Objects.nonNull(dto.getCell_voltage_11())) {
            info.setCellVoltage11(dto.getCell_voltage_11());
        }
        if (Objects.nonNull(dto.getCell_voltage_12())) {
            info.setCellVoltage12(dto.getCell_voltage_12());
        }
        if (Objects.nonNull(dto.getCell_voltage_13())) {
            info.setCellVoltage13(dto.getCell_voltage_13());
        }
        if (Objects.nonNull(dto.getCell_voltage_14())) {
            info.setCellVoltage14(dto.getCell_voltage_14());
        }
        if (Objects.nonNull(dto.getCell_voltage_15())) {
            info.setCellVoltage15(dto.getCell_voltage_15());
        }
        if (Objects.nonNull(dto.getCell_voltage_16())) {
            info.setCellVoltage16(dto.getCell_voltage_16());
        }
        if (Objects.nonNull(dto.getCell_voltage_17())) {
            info.setCellVoltage17(dto.getCell_voltage_17());
        }
        if (Objects.nonNull(dto.getCell_voltage_18())) {
            info.setCellVoltage18(dto.getCell_voltage_18());
        }
        if (Objects.nonNull(dto.getCell_voltage_19())) {
            info.setCellVoltage19(dto.getCell_voltage_19());
        }
        if (Objects.nonNull(dto.getCell_voltage_20())) {
            info.setCellVoltage20(dto.getCell_voltage_20());
        }
        info.setCellVoltageDiff(dto.getCell_voltage_diff());
        info.setOcvDiff(dto.getOcv_diff());
        info.setMaxinumChargeCurrent(dto.getMaxinum_charge_current());
        info.setDisChargeInf(dto.getDis_charge_inf());
        info.setMaxDsgCurrent(dto.getMax_dsg_current());
        info.setMaxChgCurrent(dto.getMax_chg_current());
        info.setMaxCellVoltage(dto.getMax_cell_voltage());
        info.setMinCellVoltage(dto.getMin_cell_voltage());
        info.setMaxPackTemperature(dto.getMax_pack_temperature());
        info.setMinPackTemperature(dto.getMin_pack_temperature());
        info.setTotalChargedCapacity(dto.getTotal_charged_capacity());
        info.setDtmIdxx(dto.getDtm_idxx());
        info.setDtmTemperature(dto.getDtm_temperature());
        info.setDtmLightLevel(dto.getDtm_light_level());
        info.setCreatedAt(dto.getCreated_at());
        if (Objects.nonNull(dto.getVsn())) {
            info.setVsn(dto.getVsn());
        }
        return info;
    }
}

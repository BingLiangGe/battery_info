package com.gizwits.lease.battery_log.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.battery_log.dto.BatteryInfodto;
import com.gizwits.lease.battery_log.dto.BatteryParamsDto;
import com.gizwits.lease.battery_log.entity.BatteryInfo;
import com.gizwits.lease.battery_log.dao.BatteryInfoDao;
import com.gizwits.lease.battery_log.entity.ErrMaps;
import com.gizwits.lease.battery_log.service.BatteryInfoService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.battery_log.service.ErrMapsService;
import com.gizwits.lease.util.CommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 在线电池上报信息 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-27
 */
@Slf4j
@Service
public class BatteryInfoServiceImpl extends ServiceImpl<BatteryInfoDao, BatteryInfo> implements BatteryInfoService {
    @Autowired
    private BatteryInfoDao batteryInfoDao;
    @Autowired
    private ErrMapsService errMapsService;

    @Async(value = "threadPoolTaskExecutor")
    @Override
    public void saveBatteryinfo(Integer tid, BatteryInfodto infodto) {
        BatteryParamsDto dto = new BatteryParamsDto();
        String sn = infodto.getSn();
        //BMS错误码
        String bms_error_status = Objects.isNull(infodto.getBms_error_status()) ? "" : CommonUtil.intToHex16(infodto.getBms_error_status());
        //Integer env_humidity =infodto;       // 环境湿度
        Integer chuanshu = infodto.getChuanshu();// 电芯串数
        Integer cycle_count = infodto.getCycle_count();  //循环次数（如果有），用来计算保修级别
        List<Integer> ocv_list = getOcvlist(infodto);
        String cell_voltage_list = getcellVoltageList(infodto);
        dto.setSoc(infodto.getSoc());//电量
        dto.setPack_voltage(infodto.getPack_voltage());//总包电压
        dto.setOcv_list(ocv_list);
        dto.setCell_voltage_list(cell_voltage_list);
        dto.setChuanshu(chuanshu);
        dto.setEnv_humidity(0);
        dto.setSn(infodto.getSn());
        dto.setTs(infodto.getTs().intValue());
        dto.setBms_error_status(bms_error_status);
        dto.setCell_temp_1(infodto.getCell_temp_1());
        dto.setCell_temp_2(infodto.getCell_temp_2());
        dto.setCell_temp_diff(infodto.getCell_temp_diff());
        dto.setMos_temp(infodto.getMos_temp());
        dto.setCell_voltage_diff(infodto.getCell_voltage_diff());
        infodto = errMapsService.getBatteryError(dto, infodto);

        batteryInfoDao.insertInfo(tid, infodto);
    }

    private List<Integer> getOcvlist(BatteryInfodto infodto) {
        List<Integer> ocv_list = new ArrayList<>();
        if (Objects.nonNull(infodto.getCell_voltage_1())) {
            ocv_list.add(infodto.getCell_voltage_1());
        }
        if (Objects.nonNull(infodto.getCell_voltage_2())) {
            ocv_list.add(infodto.getCell_voltage_2());
        }
        if (Objects.nonNull(infodto.getCell_voltage_3())) {
            ocv_list.add(infodto.getCell_voltage_3());
        }
        if (Objects.nonNull(infodto.getCell_voltage_4())) {
            ocv_list.add(infodto.getCell_voltage_4());
        }
        if (Objects.nonNull(infodto.getCell_voltage_5())) {
            ocv_list.add(infodto.getCell_voltage_5());
        }
        if (Objects.nonNull(infodto.getCell_voltage_6())) {
            ocv_list.add(infodto.getCell_voltage_6());
        }
        if (Objects.nonNull(infodto.getCell_voltage_7())) {
            ocv_list.add(infodto.getCell_voltage_7());
        }
        if (Objects.nonNull(infodto.getCell_voltage_8())) {
            ocv_list.add(infodto.getCell_voltage_8());
        }
        if (Objects.nonNull(infodto.getCell_voltage_9())) {
            ocv_list.add(infodto.getCell_voltage_9());
        }
        if (Objects.nonNull(infodto.getCell_voltage_10())) {
            ocv_list.add(infodto.getCell_voltage_10());
        }
        if (Objects.nonNull(infodto.getCell_voltage_11())) {
            ocv_list.add(infodto.getCell_voltage_11());
        }
        if (Objects.nonNull(infodto.getCell_voltage_12())) {
            ocv_list.add(infodto.getCell_voltage_12());
        }
        if (Objects.nonNull(infodto.getCell_voltage_13())) {
            ocv_list.add(infodto.getCell_voltage_13());
        }
        if (Objects.nonNull(infodto.getCell_voltage_14())) {
            ocv_list.add(infodto.getCell_voltage_14());
        }
        if (Objects.nonNull(infodto.getCell_voltage_15())) {
            ocv_list.add(infodto.getCell_voltage_15());
        }
        if (Objects.nonNull(infodto.getCell_voltage_16())) {
            ocv_list.add(infodto.getCell_voltage_16());
        }
        if (Objects.nonNull(infodto.getCell_voltage_17())) {
            ocv_list.add(infodto.getCell_voltage_17());
        }
        if (Objects.nonNull(infodto.getCell_voltage_18())) {
            ocv_list.add(infodto.getCell_voltage_18());
        }
        if (Objects.nonNull(infodto.getCell_voltage_19())) {
            ocv_list.add(infodto.getCell_voltage_19());
        }
        if (Objects.nonNull(infodto.getCell_voltage_20())) {
            ocv_list.add(infodto.getCell_voltage_20());
        }
        return ocv_list;
    }

    private String getcellVoltageList(BatteryInfodto infodto) {

        String cell = "";
        if (Objects.nonNull(infodto.getCell_voltage_1())) {
            cell += infodto.getCell_voltage_1() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_2())) {
            cell += infodto.getCell_voltage_2() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_3())) {
            cell += infodto.getCell_voltage_3() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_4())) {
            cell += infodto.getCell_voltage_4() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_5())) {
            cell += infodto.getCell_voltage_5() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_6())) {
            cell += infodto.getCell_voltage_6() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_7())) {
            cell += infodto.getCell_voltage_7() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_8())) {
            cell += infodto.getCell_voltage_8() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_9())) {
            cell += infodto.getCell_voltage_9() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_10())) {
            cell += infodto.getCell_voltage_10() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_11())) {
            cell += infodto.getCell_voltage_11() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_12())) {
            cell += infodto.getCell_voltage_12() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_13())) {
            cell += infodto.getCell_voltage_13() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_14())) {
            cell += infodto.getCell_voltage_14() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_15())) {
            cell += infodto.getCell_voltage_15() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_16())) {
            cell += infodto.getCell_voltage_16() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_17())) {
            cell += infodto.getCell_voltage_17() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_18())) {
            cell += infodto.getCell_voltage_18() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_19())) {
            cell += infodto.getCell_voltage_19() + ",";
        }
        if (Objects.nonNull(infodto.getCell_voltage_20())) {
            cell += infodto.getCell_voltage_20();
        }
        return cell;
    }
}

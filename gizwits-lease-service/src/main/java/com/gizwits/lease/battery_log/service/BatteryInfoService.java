package com.gizwits.lease.battery_log.service;

import com.gizwits.lease.battery_log.dto.BatteryInfodto;
import com.gizwits.lease.battery_log.entity.BatteryInfo;
import com.baomidou.mybatisplus.service.IService;
import org.springframework.scheduling.annotation.Async;

/**
 * <p>
 * 在线电池上报信息 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-27
 */
public interface BatteryInfoService extends IService<BatteryInfo> {


    void saveBatteryinfo(Integer tid,BatteryInfodto infodto);
}

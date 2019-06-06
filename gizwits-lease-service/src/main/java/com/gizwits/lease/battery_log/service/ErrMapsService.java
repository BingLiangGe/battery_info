package com.gizwits.lease.battery_log.service;

import com.gizwits.lease.battery_log.dto.BatteryInfodto;
import com.gizwits.lease.battery_log.dto.BatteryParamsDto;
import com.gizwits.lease.battery_log.entity.BatteryInfo;
import com.gizwits.lease.battery_log.entity.ErrMaps;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 注意：表中的id须预留1000作为电容测试故障
999为所有故障(电池列表筛选) 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-06-04
 */
public interface ErrMapsService extends IService<ErrMaps> {
    /**
     * 获取上报数据具体错误类型
     * @param paramsDto
     * @return
     */
    BatteryInfodto getBatteryError(BatteryParamsDto paramsDto,BatteryInfodto batteryInfodto);
}

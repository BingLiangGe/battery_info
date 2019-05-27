package com.gizwits.lease.battery_log.service.impl;

import com.gizwits.lease.battery_log.entity.BatteryInfo;
import com.gizwits.lease.battery_log.dao.BatteryInfoDao;
import com.gizwits.lease.battery_log.service.BatteryInfoService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 在线电池上报信息 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-27
 */
@Service
public class BatteryInfoServiceImpl extends ServiceImpl<BatteryInfoDao, BatteryInfo> implements BatteryInfoService {
	
}

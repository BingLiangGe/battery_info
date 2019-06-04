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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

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
            batteryInfoDao.insertInfo(tid, infodto);
    }

}

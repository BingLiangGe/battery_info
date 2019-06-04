package com.gizwits.lease.battery_log.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.battery_log.dto.BatteryParamsDto;
import com.gizwits.lease.battery_log.entity.ErrMaps;
import com.gizwits.lease.battery_log.dao.ErrMapsDao;
import com.gizwits.lease.battery_log.service.BatteryDetectService;
import com.gizwits.lease.battery_log.service.ErrMapsService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.util.HttpUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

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

    /**
     * 获取上报数据具体错误类型
     *
     * @param paramsDto
     * @return
     */
    @Async
    @Override
    public Integer getBatteryError(BatteryParamsDto paramsDto) {
        List<ErrMaps> errMapsList = selectList(new EntityWrapper<ErrMaps>().orderBy("priority", true));
        for (ErrMaps maps : errMapsList) {
            try {
                Class cls = Class.forName(BatteryDetectService.class.getName());
                Constructor c = cls.getConstructor();
                Object obj = c.newInstance();
                Method m = cls.getMethod(maps.getFuncName(), BatteryParamsDto.class);
                Object so = m.invoke(obj, paramsDto);
                if (so.equals(true)) {
                    //跳出循环
                    sendToMsgDMS();
                    break;
                }
            } catch (Exception ex) {
                log.error("解析电池预警异常：" + ex.getMessage());
            }
        }
        return 0;
    }
    private void sendToMsgDMS(){
        //HttpUtils.sendPushMes();
    }
}

package com.gizwits.lease.battery_log.dao;

import com.gizwits.lease.battery_log.dto.BatteryInfodto;
import com.gizwits.lease.battery_log.entity.BatteryInfo;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
  * 在线电池上报信息 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-05-27
 */
public interface BatteryInfoDao extends BaseMapper<BatteryInfo> {
    void insertInfo(
            @Param("tid") Integer tid,
            @Param("info") BatteryInfodto dto
    );
}
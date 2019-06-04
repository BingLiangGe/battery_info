package com.gizwits.lease.battery_log.dao;

import com.gizwits.lease.battery_log.entity.ErrMaps;
import com.baomidou.mybatisplus.mapper.BaseMapper;

/**
 * <p>
  * 注意：表中的id须预留1000作为电容测试故障
999为所有故障(电池列表筛选) Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-06-04
 */
public interface ErrMapsDao extends BaseMapper<ErrMaps> {

}
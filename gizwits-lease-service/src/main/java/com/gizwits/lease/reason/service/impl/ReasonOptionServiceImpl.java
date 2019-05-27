package com.gizwits.lease.reason.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.enums.ReasonOptionType;
import com.gizwits.lease.reason.service.ReasonOptionService;
import com.google.gson.JsonObject;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 下拉框 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-03-11
 */
@Service
public class ReasonOptionServiceImpl implements ReasonOptionService {

    @Override
    public Map<Integer,JSONArray> getReasonOptionByType(Integer type) {

        String reasonOption1 = SysConfigUtils.get(CommonSystemConfig.class).getReasonOption();
        JSONObject jsonObject = JSONObject.parseObject(reasonOption1);
        Map<Integer,JSONArray> map = new HashMap<>();
        if(ReasonOptionType.NORMAL.getCode().equals(type)){ //设置正常下拉框
            JSONArray jsonArray = jsonObject.getJSONArray(ReasonOptionType.NORMAL.getCode().toString());
            map.put(ReasonOptionType.NORMAL.getCode(),jsonArray);
        } else if (ReasonOptionType.PROHIBIT.getCode().equals(type)){ //禁用/启用下拉框
            JSONArray enable = jsonObject.getJSONArray(ReasonOptionType.ENABLE.getCode().toString());
            map.put(ReasonOptionType.ENABLE.getCode(),enable);
            JSONArray prohtbit = jsonObject.getJSONArray(ReasonOptionType.PROHIBIT.getCode().toString());
            map.put(ReasonOptionType.PROHIBIT.getCode(),prohtbit);
        } else {  //通用配置的下拉框，传配置的key
            JSONArray jsonArray = jsonObject.getJSONArray(type.toString());
            map.put(type,jsonArray);
        }
        return map;
    }

}

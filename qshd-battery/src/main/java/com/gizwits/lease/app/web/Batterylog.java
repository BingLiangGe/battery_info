package com.gizwits.lease.app.web;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.battery_log.dto.BatteryInfodto;
import com.gizwits.lease.battery_log.dto.BatteryParamsDto;
import com.gizwits.lease.battery_log.service.BatteryInfoService;
import com.gizwits.lease.redis.RedisService;
import com.qshd.util.kafka.QshdKafkaProducer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: batterylog
 * Author:   fuzball
 * Date:     2019/5/25 17:53
 * Description: ${DESCRIPTION}
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
@RestController
@RequestMapping("/battery/log")
@EnableSwagger2
@Api(description = "微信app 请求接口")
public class Batterylog extends BaseController {
    Logger logger = LoggerFactory.getLogger(Batterylog.class);
    private AtomicInteger count = new AtomicInteger(0);
    private static long logid = 0;
    @Autowired
    private RedisService redisService;
    @Autowired
    private BatteryInfoService batteryInfoService;
    @Autowired
    @Qualifier("cabinetBatteryLogProducer")
    private QshdKafkaProducer cabinetBatteryLogProducer;

    @Autowired
    @Qualifier("cabinetBatteryWarningLogProducer")
    private QshdKafkaProducer cabinetBatteryWarningLogProducer;

    @ApiOperation(value = "插入日志", notes = "插入日志",consumes = "application/json")
    @RequestMapping(value = "/savelog",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject<BatteryInfodto> savelog(@RequestBody @Valid String requestObject ){
        /*BatteryInfo batteryInfo = batteryInfoService.selectOne(new EntityWrapper<BatteryInfo>().eq("logid","1015602428995437096"));
        logger.info(new Gson().toJson(batteryInfo));*/
        String logNum = String.valueOf(getLogID());
        BatteryInfodto infodto = JSONObject.parseObject(requestObject,BatteryInfodto.class);
        infodto.setWarning(0);
        infodto.setLogid(logNum);
        try {
            Integer tid = getTid();
//            cabinetBatteryLogProducer.send(JSONObject.toJSONString(infodto));
            batteryInfoService.saveBatteryinfo(tid,infodto);
        } catch (Exception ex) {
            logger.error("插入错误：" + ex.getMessage());
        }
        return success();
    }
    @ApiOperation(value = "插入告警的日志", notes = "插入告警的日志",consumes = "application/json")
    @RequestMapping(value = "/saveWarninglog",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject<BatteryInfodto> saveWarninglog(@RequestBody @Valid String requestObject ){
        String logNum = String.valueOf(getLogID());
        BatteryInfodto infodto = JSONObject.parseObject(requestObject,BatteryInfodto.class);
        infodto.setWarning(1);
        infodto.setLogid(logNum);
        try {
            Integer tid = getTid();
            logger.warn("插入告警日志：{}",infodto.getLogid());
//            cabinetBatteryWarningLogProducer.send(JSONObject.toJSONString(infodto));
            batteryInfoService.saveBatteryinfo(tid,infodto);
        } catch (Exception ex) {
            logger.error("插入错误：" + ex.getMessage());
        }
        return success();
    }
    private Integer getTid() {
        Calendar c = Calendar.getInstance();
        Integer day = c.get(Calendar.DAY_OF_MONTH);    //获取当前天数
        double num = (double)day/2;
        double tid = Math.ceil(num);
        return (int)tid;
    }

    public synchronized long getLogID() {
        //long logid = redisService.getLogID();
        //logger.warn("getand:" + count.get()+" logid:"+logid);
        if (logid == 0) {
            logid = LeaseUtil.generateLogID(1) + count.incrementAndGet();
        }else{
            if (count.get() > 999) {
                count.set(0);
                logid = LeaseUtil.generateLogID(1);
            }else {
                logid = logid +1;// count.incrementAndGet();
            }
        }
        //redisService.cacheLogID(String.valueOf(logid));
        return logid;
    }

    /**
     * 发送告警到DMS
     *
     * @param paramsDto
     */

    public void askMsgToDMS(BatteryParamsDto paramsDto) {

    }
}

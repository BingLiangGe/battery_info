package com.gizwits.lease.redis;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.config.GizwitsBootConfig;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.utils.DateUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * Created by kufufu on 2017/4/1.
 */
@SuppressWarnings("unchecked")
@Service
public class RedisService {

    @Resource(name = "redisTemplate")
    private RedisTemplate redisTemplate;

    @Autowired
    private GizwitsBootConfig gizwitsBootConfig;

    private static final Logger logger = LoggerFactory.getLogger(RedisService.class);

    private final static String WARNING_BATTERY_EARLY_LOGID = "CURRENT_LOGID";
    private final static String WARNING_BATTERY_EARLY_MSGURL = "CURRENT_MSGURL";
    private final static String WARNING_BATTERY_EARLY_ERRORMAPS = "CURRENT_BATTERY_ERRORMAPS";

    private static final int LOCK_AUTO_EXPIRE_TIME_SECOND = 40;
    private static final int LOCK_FORCE_CLEAR_TIME_MINUTE = 10;

    private final static String CURRENT_ONLINE_STATUS_PREFIX = "_CURRENT_ONLINE_STATUS_";
    private final static String CURRENT_DATA_STATUS_PREFIX = "_CURRENT_DATA_STATUS_";
    private final static String ORDER_STATUS_PREFIX = "_ORDER_STATUS_";
    private final static String PRODUCT_DATA_PREFIX = "_PRODUCT_DATA_";
    private final static String ACCESS_TOKEN_PREFIX = "_ACCESS_TOKEN_";
    private final static String WX_CONFIG_PREFIX = "_WX_CONFIG_";
    private final static String WX_USER_INFO_ACCESS_TOKEN_PREFIX = "_WX_USER_INFO_ACCESS_TOKEN_PREFIX_";//微信获取用户信息开放接口AccessToken,不同于微信其他接口的AccessToken
    private final static String WX_USER_INFO_REFRESH_TOKEN_PREFIX = "_WX_USER_INFO_REFRESH_TOKEN_PREFIX_";//微信获取用户信息开放接口AccessToken,用于获取新的AccessToken,有效期30天
    private final static String JSAPI_TICKET_PREFIX = "_JSAPI_TICKET_";
    private final static String GIZWITS_ACCESS_TOKEN_PREFIX = "_GIZWITS_ACCESS_TOKEN_PREFIX_";
    private final static String GIZWITS_USER_TOKEN_PREFIX = "_GIZWITS_USER_TOKEN_PREFIX_";//机智云UserToken
    private final static String DEVICE_LOCK_BY_ORDER = "_DEVICE_LOCK_BY_ORDER_";//用户下单锁定设备,防止其他人下单
    private final static String DEVICE_CONTROL_COMMAND_PREFIX = "_DEVICE_CONTROL_COMMAND_PREFIX_";//用户通过后台下发指令时,如果设备离线,暂时缓存下发的指令,等设备上线的时候立刻下发指令
    private final static String PRODUCT_STATUS_COMMAND_PREFIX = "_PRODUCT_STATUS_COMMAND_PREFIX_";//产品状态指令
    private final static String PRODUCT_MONIT_DATAPOINT_PREFIX = "_PRODUCT_MONIT_DATAPOINT_PREFIX_";//产品要监控变动的数据点
    private final static String USER_TOKEN = "_USER_TOKEN_";
    private final static String UID = "_UID_";
    private final static String APP_USER_TOKEN = "_APP_USER_TOKEN_";
    private final static String DEVICE_CLOCK_CORRECT = "_DEVICE_CLOCK_CORRECT_";
    private final static String PICTURE_CODE = "PICTURE_CODE";
    private final static String REGISTER_MESSAGE_CODE = "REGISTER_MESSAGE_CODE";
    private final static String FORGET_MESSAGE_CODE = "FORGET_MESSAGE_CODE";
    private final static String ADMIN_MESSAGE_CODE = "ADMIN_MESSAGE_CODE";
    private final static String BIND_MESSAGE_CODE = "_BIND_MESSAGE_CODE_";
    private final static String CHANGE_MESSAGE_CODE = "CHANGE_MESSAGE_CODE";
    private final static String ORDER_LEASING_REMINDING = "_ORDER_LEASING_REMINDING_";//订单消息推送

    private static final String WX_CARD_API_TICKET_PREFIX = "WX_CARD_TICKET_"; // 微信卡券API ticket
    private static final String WX_CARD_SYNC = "WX_CARD_SYNC"; // 微信卡券同步状态
    private static final String WX_CARD_DETAIL_PREFIX = "WX_CARD_DETAIL_"; // 微信卡券详情

    private static final String BOLIWEI_CTRL_REPLY = "BOLIWEI_CTRL_REPLY"; // 博力威租借指令回复
    private static final String BOLIWEI_CTRL_STATE = "BOLIWEI_CTRL_STATE_"; // 博力威指令执行状态
    private static final String BOLIWEI_DOOR = "BOLIWEI_DOOR"; // 博力威的门
    private static final String BOLIWEI_FAULT_DOOR_OP_CONFIG_R ="FAULT_DOOR_OP_CONFIG_R";//设置故障仓缓存
    private static final String BOLIWEI_CABINET_BIND_USER_COUNT="CABINET_BIND_USER_COUNTS";
    private static final String QSHD_TIMER_QUERY="QSHD_TIMER_QUERY";
    private static final String QSHD_CABINET_LOWBATTERY="QSHD_CABINET_LOWBATTERY_";
    private static final String QSHD_OPEN_DOOR_TIME="QSHD_OPEN_DOOR_TIME";

    private static final String DMS_BATTERY_CABINET="DMS_BATTERY_CABINET"; //DMS电池缓存

    private static final String DMS_BATCH_NUMBER="DMS_BATCH_NUMBER"; //DMS批次存储



    private static final String QSHD_CABINET_PRE_ORDER="QSHD_CABINET_ORDER";
    private static final String  QSHD_CABINET_CTRL_USER="QSHD_CABINET_CTRL_USER_";
    //PIN码缓存
    private static final String QSHD_CABINET_PIN = "CABINET_USER_PIN_";

    private final static String DMS_APP_USER_TOKEN = "DMS_QSHD_APP_USER_TOKEN";
    private final static String DMS_SYS_USER_TOKEN = "DMS_QSHD_SYS_USER_TOKEN";

    private final static String WARNING_BATTERY_EARLY_CONFIG = "WARNING_BATTERY_EARLY_CONFIG";
    /**
     * 手机验证码
     */
    private final static String MOBILE_CODE_PREFIX = "MOBILE_CODE_";

    @Autowired
    private SysUserExtService sysUserExtService;



    public boolean deleteOrderLeaseRemind(String time) {
        if(!StringUtils.isEmpty(time) ) {
            if(containsOrderLeaseRemind(time)) {
                return Boolean.valueOf(redisTemplate.opsForHash().delete(ORDER_LEASING_REMINDING, time).toString());
            }
        }
        return false;
    }

    public boolean deleteAllOrderLeaseRemind(){
        return Boolean.valueOf(redisTemplate.opsForHash().delete(ORDER_LEASING_REMINDING).toString());
    }

    public boolean containsOrderLeaseRemind(String time) {
        if (StringUtils.isEmpty(time)) {
            return false;
        }
        return redisTemplate.opsForHash().hasKey(ORDER_LEASING_REMINDING,time);
    }


    /*********************************************************************/
    /************************ 注册短信验证码的缓存    *********************/
    /*********************************************************************/
    public void cacheRegisterMessageCode(String mobile,String code,Long expire){
        if (StringUtils.isEmpty(mobile)|| StringUtils.isEmpty(code)){
            return;
        }
        redisTemplate.opsForValue().set(REGISTER_MESSAGE_CODE+mobile,code,expire,TimeUnit.SECONDS);
    }

    public String getRegisterMessageCode(String mobile){
        if (StringUtils.isEmpty(mobile))
            return null;
        Object result = redisTemplate.opsForValue().get(REGISTER_MESSAGE_CODE + mobile);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }


    /*********************************************************************/
    /************************ 忘记密码短信验证码的缓存    *********************/
    /*********************************************************************/

    public void cacheForgetMessageCode(String mobile,String code,Long expire){
        if (StringUtils.isEmpty(mobile)|| StringUtils.isEmpty(code)){
            return;
        }
        redisTemplate.opsForValue().set(FORGET_MESSAGE_CODE+mobile,code,expire,TimeUnit.SECONDS);
    }

    public String getForgetMessageCode(String mobile){
        if (StringUtils.isEmpty(mobile))
            return null;
        Object result = redisTemplate.opsForValue().get(FORGET_MESSAGE_CODE + mobile);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }
    
    /*********************************************************************/
    /************************ 更换用户手机号短信验证码的缓存    *********************/
    /*********************************************************************/

    public void cacheChangeMessageCode(String mobile,String code,Long expire){
        if (StringUtils.isEmpty(mobile)|| StringUtils.isEmpty(code)){
            return;
        }
        redisTemplate.opsForValue().set(CHANGE_MESSAGE_CODE + mobile,code,expire,TimeUnit.SECONDS);
    }

    public String getChangeMessageCode(String mobile){
        if (StringUtils.isEmpty(mobile))
            return null;
        Object result = redisTemplate.opsForValue().get(CHANGE_MESSAGE_CODE + mobile);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }
    
    
    
    
    /*********************************************************************/
    /************************ 管理员忘记密码验证码的缓存    *********************/
    /*********************************************************************/

    public void cacheAdminMessageCode(String mobile,String code,Long expire){
        if (StringUtils.isEmpty(mobile)|| StringUtils.isEmpty(code)){
            return;
        }
        redisTemplate.opsForValue().set(ADMIN_MESSAGE_CODE+mobile,code,expire,TimeUnit.SECONDS);

    }
    public String getAdminMessageCode(String mobile){
        if (StringUtils.isEmpty(mobile))
            return null;
        Object result = redisTemplate.opsForValue().get(ADMIN_MESSAGE_CODE + mobile);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }



    /*********************************************************************/
    /************************ 图形验证码的缓存    *********************/
    /*********************************************************************/
    public void cachePictureCode(String key,String code){
        if (StringUtils.isEmpty(key)|| StringUtils.isEmpty(code)){
            return;
        }
        redisTemplate.opsForHash().put(PICTURE_CODE,key,code);
    }

    public String getPictureCode(String key){
        if (StringUtils.isEmpty(key)){
            return null;
        }
        return String.valueOf(redisTemplate.opsForHash().get(PICTURE_CODE,key));
    }


/*********************************************************************/
/************************ 绑定验证码的缓存    *********************/
    /*********************************************************************/

    public void cacheBindMessageCode(String mobile,String code,Long expire){
        if (StringUtils.isEmpty(mobile)|| StringUtils.isEmpty(code)){
            return;
        }
        redisTemplate.opsForValue().set(BIND_MESSAGE_CODE+mobile,code,expire,TimeUnit.SECONDS);
    }
    public String getBindMessageCode(String mobile){
        if (StringUtils.isEmpty(mobile))
            return null;
        Object result = redisTemplate.opsForValue().get(BIND_MESSAGE_CODE + mobile);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    /*********************************************************************/
    /************************ 需要时钟校准的设备缓存    *********************/
    /*********************************************************************/
    public void cacheNeedClockCorrectDevice(String productKey, String mac) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(mac))
            return;
        redisTemplate.opsForHash().put(DEVICE_CLOCK_CORRECT, productKey + mac, mac);
    }



    public boolean containNeedClockCorrectDevice(String productKey, String mac) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(mac))
            return false;
        return redisTemplate.opsForHash().hasKey(DEVICE_CLOCK_CORRECT, productKey + mac);
    }

    public boolean deleteNeedClockCorrectDevice(String productKey, String mac) {
        if(!StringUtils.isEmpty(productKey) && !StringUtils.isEmpty(mac)) {
            if(containNeedClockCorrectDevice(productKey,mac)) {
                return Boolean.valueOf(redisTemplate.opsForHash().delete(DEVICE_CLOCK_CORRECT, productKey + mac).toString());
            }
        }
        return false;
    }


    /*********************************************************************/
    /************************ 运营后台开仓时间缓存  *********************/
    /*********************************************************************/
    public void cacheOpenDoorTime(String mac,Date time){
        if(StringUtils.isEmpty(mac) || time == null){
            return;
        }
        redisTemplate.opsForHash().put(QSHD_OPEN_DOOR_TIME,mac,time);
    }

    public Date getOpenDoorTime(String mac) throws ParseException {
        if(StringUtils.isEmpty(mac)){
            return null;
        }
        Date result = null;
        if(redisTemplate.opsForHash().hasKey(QSHD_OPEN_DOOR_TIME,mac)){
            String time = redisTemplate.opsForHash().get(QSHD_OPEN_DOOR_TIME,mac).toString();
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US);
            result = sdf.parse(time);
        }
        return result;
    }

    public void deleteOpenDoorTime(String mac){
        if(StringUtils.isEmpty(mac)){
            return;
        }
        if(redisTemplate.opsForHash().hasKey(QSHD_OPEN_DOOR_TIME,mac)){
            redisTemplate.opsForHash().delete(QSHD_OPEN_DOOR_TIME,mac);
        }
    }

    /*********************************************************************/
    /************************ 产品监控变动数据点的缓存  *********************/
    /*********************************************************************/
    public void cacheProductMonitPoint(String productKey, String jsonObject) {
        if (StringUtils.isEmpty(productKey) || null == jsonObject)
            return;
        redisTemplate.opsForHash().put(PRODUCT_MONIT_DATAPOINT_PREFIX, productKey, jsonObject);
    }


    public boolean containProductMoint(String productKey) {
        if (StringUtils.isEmpty(productKey))
            return false;
        return redisTemplate.opsForHash().hasKey(PRODUCT_MONIT_DATAPOINT_PREFIX, productKey);
    }

    public boolean deleteProductMonit(String productKey) {
        if(!StringUtils.isEmpty(productKey)) {
            if(containProductMoint(productKey)) {
                return Boolean.valueOf(redisTemplate.opsForHash().delete(PRODUCT_MONIT_DATAPOINT_PREFIX, productKey).toString());
            }
        }
        return false;
    }


    /**
     * 故障仓门禁用启用状态回应结果缓存
     * @param mac
     * @param doorIndex
     * @param EnableStatus
     */
    public void cacheFaultDoorOpConfigRCommand(String mac, Integer doorIndex, Integer EnableStatus) {
        if (StringUtils.isEmpty(mac) || Objects.isNull(doorIndex) || Objects.isNull(EnableStatus)) {
            return;
        }
        redisTemplate.opsForHash().put(BOLIWEI_FAULT_DOOR_OP_CONFIG_R, mac + "_" + doorIndex, EnableStatus);
    }

    /**
     * 获取故障仓门禁用启用状态回应结果缓存
     * @param mac
     * @param doorIndex
     *
     */
    public Integer  getFaultDoorOpConfigRCommand(String mac, Integer doorIndex) {
        if (StringUtils.isEmpty(mac) || Objects.isNull(doorIndex)) {
            return null;
        }
        Object result = null;
        result =   redisTemplate.opsForHash().get(BOLIWEI_FAULT_DOOR_OP_CONFIG_R, mac + "_" + doorIndex);
        if (result == null) {
            return null;
        }
        return  Integer.valueOf(result.toString());
    }


    public boolean containsProductStatusCommand(String productKey, String status) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(status)) {
            return false;
        }
        return redisTemplate.opsForHash().hasKey(PRODUCT_STATUS_COMMAND_PREFIX, productKey + "_" + status);
    }

    public boolean deleteProductStatusCommand(String productKey, String status) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(status)) {
            return false;
        }
        if (containsProductStatusCommand(productKey, status)) {
            return Boolean.valueOf(redisTemplate.opsForHash().delete(PRODUCT_STATUS_COMMAND_PREFIX, productKey + "_" + status).toString());
        }
        return false;
    }


    /*****************************************************************/
    /****************** 设备离线时下发指令的缓存  ***************/
    /***********************************************************/
    public void cacheDeviceControlCommand(String productKey, String mac, String command) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(mac) || StringUtils.isEmpty(command))
            return;
        redisTemplate.opsForHash().put(DEVICE_CONTROL_COMMAND_PREFIX, productKey + "_" + mac, command);
    }

    public JSONObject getDeviceControlCommand(String productKey, String mac) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(mac))
            return null;
        if (redisTemplate.opsForHash().hasKey(DEVICE_CONTROL_COMMAND_PREFIX, productKey + "_" + mac)) {
            return JSONObject.parseObject(redisTemplate.opsForHash().get(DEVICE_CONTROL_COMMAND_PREFIX, productKey + "_" + mac).toString());
        }
        return null;
    }

    public boolean containsDeviceControlCommand(String productKey, String mac) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(mac))
            return false;
        return redisTemplate.opsForHash().hasKey(DEVICE_CONTROL_COMMAND_PREFIX, productKey + "_" + mac);
    }

    public boolean removeDeviceControlCommand(String productKey, String mac) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(mac))
            return false;
        if (redisTemplate.opsForHash().hasKey(DEVICE_CONTROL_COMMAND_PREFIX, productKey + "_" + mac)) {
            return Boolean.valueOf(redisTemplate.opsForHash().delete(DEVICE_CONTROL_COMMAND_PREFIX, productKey + "_" + mac).toString());
        }
        return false;
    }


    /*****************************************************************/
    /****************** 用户下单后会将设备锁定一段时间 ***************/
    /***********************************************************/
    public void cacheDeviceLockByOrder(String deviceId, String openid, Long lockSeconds) {
        if (StringUtils.isEmpty(deviceId) || StringUtils.isEmpty(openid) || lockSeconds == null) {
            return;
        }
        redisTemplate.opsForValue().set(DEVICE_LOCK_BY_ORDER + deviceId, openid, lockSeconds, TimeUnit.SECONDS);
    }

    public boolean containDeviceLockByOrder(String deviceId) {
        if (StringUtils.isEmpty(deviceId))
            return false;
        return redisTemplate.opsForValue().get(DEVICE_LOCK_BY_ORDER + deviceId) != null;
    }

    public String getDeviceLockByOpenidAndOrder(String deviceId) {
        if (StringUtils.isEmpty(deviceId))
            return null;
        if (redisTemplate.opsForValue().get(deviceId) != null) {
            return redisTemplate.opsForValue().get(DEVICE_LOCK_BY_ORDER + deviceId).toString();
        }
        return null;
    }

    public boolean removeDeviceFromLockByOrder(String deviceId) {
        if (StringUtils.isEmpty(deviceId))
            return false;
        if (redisTemplate.opsForValue().get(DEVICE_LOCK_BY_ORDER + deviceId) != null) {
            redisTemplate.delete(DEVICE_LOCK_BY_ORDER + deviceId);
            return true;
        }
        return false;
    }

    /***********************************************************/
    /****************** Gizwits UserToken 相关*****************/
    /***********************************************************/
    public void cacheGizwitsUserToken(String productKey, String token, long expire) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(token))
            return;
        redisTemplate.opsForValue().set(GIZWITS_USER_TOKEN_PREFIX + productKey, token, expire, TimeUnit.SECONDS);
    }

    public String getGizwitsUserToken(String productKey) {
        if (StringUtils.isEmpty(productKey))
            return null;
        Object result = redisTemplate.opsForValue().get(GIZWITS_USER_TOKEN_PREFIX + productKey);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    /**
     * 将匿名用户的userToken保存
     *
     * @param uid
     * @param token
     * @param expire
     */
    public void setUserToken(String productKey, String uid, String token, long expire) {
        if (StringUtils.isEmpty(uid) || StringUtils.isEmpty(token) || StringUtils.isEmpty(productKey)) {
            return;
        }
        redisTemplate.opsForValue().set(UID + productKey, uid, expire, TimeUnit.SECONDS);
        redisTemplate.opsForValue().set(USER_TOKEN + productKey, token, expire, TimeUnit.SECONDS);
    }

    public void setUserTokenByUsername(String username, String uid, String token, long expire) {
        if (StringUtils.isEmpty(uid) || StringUtils.isEmpty(token) || StringUtils.isEmpty(username)) {
            return;
        }
        Long time = 6*24*60*60L;
        redisTemplate.opsForValue().set(UID + username, uid, expire, TimeUnit.SECONDS);
        redisTemplate.opsForValue().set(USER_TOKEN + username, token, time, TimeUnit.SECONDS);
    }

    /**
     * 根据产品获取当前uid对应的userToken
     *
     * @param productKey
     * @return
     */
    public String getUserToken(String productKey) {
        if (StringUtils.isEmpty(productKey))
            return null;
        Object result = redisTemplate.opsForValue().get(USER_TOKEN + productKey);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }


    /**
     * 根据产品获取当前openid对应的userToken
     *
     * @param username
     * @return
     */
    public String getUserTokenByUserName(String username) {
        if (StringUtils.isEmpty(username))
            return null;
        Object result = redisTemplate.opsForValue().get(USER_TOKEN + username);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    /**
     * 根据productKey获取Uid
     *
     * @param productKey
     * @return
     */
    public String getUid(String productKey) {
        if (StringUtils.isEmpty(productKey))
            return null;
        Object result = redisTemplate.opsForValue().get(UID + productKey);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }


    /**
     * 根据openid获取Uid
     *
     * @param username
     * @return
     */
    public String getUidByUsername(String username) {
        if (StringUtils.isEmpty(username))
            return null;
        Object result = redisTemplate.opsForValue().get(UID + username);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }


    /***********************************************************/
    /****************** Gizwits AccessToken 相关*****************/
    /***********************************************************/
    public void cacheGizwitsAccessToken(String productKey, String token, long expire) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(token))
            return;
        redisTemplate.opsForValue().set(GIZWITS_ACCESS_TOKEN_PREFIX + productKey, token, expire, TimeUnit.SECONDS);
    }

    public String getGizwitsAccessTokenPrefix(String productKey) {
        if (StringUtils.isEmpty(productKey))
            return null;
        Object result = redisTemplate.opsForValue().get(GIZWITS_ACCESS_TOKEN_PREFIX + productKey);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    public boolean removeGizwitsAccessToken(String productKey) {
        if (StringUtils.isEmpty(productKey))
            return false;
        if (redisTemplate.opsForValue().get(GIZWITS_ACCESS_TOKEN_PREFIX + productKey) != null) {
            redisTemplate.delete(GIZWITS_ACCESS_TOKEN_PREFIX + productKey);
            return true;
        }
        return false;
    }


    /***********************************************************/
    /****************** JSAPITicket 相关*************************/
    /***********************************************************/
    public void cacheJSAPITicket(String wxId, String ticketObject, long expire) {
        if (StringUtils.isEmpty(wxId) || StringUtils.isEmpty(ticketObject))
            return;
        redisTemplate.opsForValue().set(JSAPI_TICKET_PREFIX + wxId, ticketObject, expire, TimeUnit.SECONDS);
    }

    public String getJSAPITicket(String wxId) {
        if (StringUtils.isEmpty(wxId))
            return null;
        Object result = redisTemplate.opsForValue().get(JSAPI_TICKET_PREFIX + wxId);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    public boolean containJSAPITicket(String wxId) {
        return !StringUtils.isEmpty(getJSAPITicket(wxId));
    }

    /***********************************************************/
    /****************** Wx AccessToken 相关*********************/
    /***********************************************************/
    public void cacheAccessToken(String wxId, String token, long expire) {
        if (StringUtils.isEmpty(wxId) || StringUtils.isEmpty(token))
            return;
        redisTemplate.opsForValue().set(ACCESS_TOKEN_PREFIX + wxId, token, expire, TimeUnit.SECONDS);
    }

    public String getAccessToken(String wxId) {
        if (StringUtils.isEmpty(wxId))
            return null;
        Object result = redisTemplate.opsForValue().get(ACCESS_TOKEN_PREFIX + wxId);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    public void deleteAccessToken(String wxId) {
        String key = ACCESS_TOKEN_PREFIX + wxId;
        if (redisTemplate.hasKey(key)) {
            redisTemplate.delete(key);
            logger.info("redis delete wx accesstoken key:{}", key);
        } else {
            logger.warn("redis wx accesstoken key:{} not exists", key);
        }
    }

    /****************************************************************/
    /***************** WxUser Userinfo  AccessToken 相关******************/
    /***************** 获取微信用户基本信息AccessToken,不同于其他AccessToken ******************/
    /***********************************************************/
    public void cacheWxUserInfoAccessToken(String openid, String accessToken) {
        if (StringUtils.isEmpty(openid) || StringUtils.isEmpty(accessToken))
            return;
        redisTemplate.opsForValue().set(WX_USER_INFO_ACCESS_TOKEN_PREFIX + openid, accessToken, 6800L, TimeUnit.SECONDS);
    }

    public String getWxUserInfoAccessToken(String openid) {
        if (StringUtils.isEmpty(openid))
            return null;
        Object result = redisTemplate.opsForValue().get(WX_USER_INFO_ACCESS_TOKEN_PREFIX + openid);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    public void cacheWxUserInfoRefreshToken(String openid, String refreshToken) {
        if (StringUtils.isEmpty(openid) || StringUtils.isEmpty(refreshToken))
            return;
        redisTemplate.opsForValue().set(WX_USER_INFO_REFRESH_TOKEN_PREFIX + openid, refreshToken, 29 * 24 * 60 * 60L, TimeUnit.SECONDS);//设置29天失效
    }

    public String getWxUserInfoRefreshToken(String openid) {
        if (StringUtils.isEmpty(openid))
            return null;
        Object result = redisTemplate.opsForValue().get(WX_USER_INFO_REFRESH_TOKEN_PREFIX + openid);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }


    /***********************************************************/
    /****************** Product 产品相关*************************/
    /***********************************************************/
    public void cacheProductData(String productKey, String jsonData) {
        if (StringUtils.isEmpty(productKey) || jsonData == null)
            return;
        redisTemplate.opsForHash().put(PRODUCT_DATA_PREFIX, productKey, jsonData);
    }

    public boolean containsProductData(String productKey) {
        if (StringUtils.isEmpty(productKey)) {
            return false;
        }
        return redisTemplate.opsForHash().hasKey(PRODUCT_DATA_PREFIX, productKey);
    }


    public boolean deleteProduct(String productKey) {
        if(!StringUtils.isEmpty(productKey)) {
            if(containsProductData(productKey)) {
                return Boolean.valueOf(redisTemplate.opsForHash().delete(PRODUCT_DATA_PREFIX, productKey).toString());
            }
        }

        return false;
    }

    /***********************************************************/
    /******************Device 设备在线相关***********************/
    /***********************************************************/
    public void cacheDeviceOnlineStatus(String productKey, String mac, Boolean onOffLineStatus) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(mac) || onOffLineStatus == null)
            return;
        redisTemplate.opsForHash().put(CURRENT_ONLINE_STATUS_PREFIX, productKey + "_" + mac, onOffLineStatus);
    }

    public Boolean containDeviceOnlineStatus(String productKey, String mac) {
        if (StringUtils.isEmpty(mac) || StringUtils.isEmpty(productKey))
            return false;
        if (redisTemplate.opsForHash().hasKey(CURRENT_ONLINE_STATUS_PREFIX, productKey + "_" + mac)) {
            return Boolean.valueOf(redisTemplate.opsForHash().get(CURRENT_ONLINE_STATUS_PREFIX, productKey + "_" + mac).toString());
        }
        return false;
    }

    /***********************************************************/
    /******************Device 设备实时状态***********************/
    /***********************************************************/
    public boolean containsDeviceCurrentStatusData(String productKey, String mac) {
        if (StringUtils.isEmpty(mac) || StringUtils.isEmpty(productKey))
            return false;
        return redisTemplate.opsForHash().hasKey(CURRENT_DATA_STATUS_PREFIX, productKey + "_" + mac);
    }

    public void cacheDeviceCurrentStatus(String productKey, String mac, JSONObject jsonObject) {
        if (StringUtils.isEmpty(mac) || jsonObject == null || StringUtils.isEmpty(productKey))
            return;
        jsonObject.put("status_time", new Date());
        redisTemplate.opsForHash().put(CURRENT_DATA_STATUS_PREFIX, productKey + "_" + mac, jsonObject);
    }

    public JSONObject getDeviceCurrentStatus(String productKey, String mac) {
        if (redisTemplate.opsForHash().hasKey(CURRENT_DATA_STATUS_PREFIX, productKey + "_" + mac)) {
            return JSONObject.parseObject(redisTemplate.opsForHash().get(CURRENT_DATA_STATUS_PREFIX, productKey + "_" + mac).toString());
        }
        return null;
    }

    /***********************************************************/
    /******************Order 订单相关****************************/
    /***********************************************************/
    public void cacheUsingOrder(String mac, JSONObject jsonObject) {
        if (StringUtils.isEmpty(mac) || null == jsonObject)
            return;
        redisTemplate.opsForHash().put(ORDER_STATUS_PREFIX, mac, jsonObject);
    }

    public JSONObject getUsingOrder(String mac) {
        if (StringUtils.isEmpty(mac))
            return null;
        if (redisTemplate.opsForHash().hasKey(ORDER_STATUS_PREFIX, mac)) {
            return JSONObject.parseObject(redisTemplate.opsForHash().get(ORDER_STATUS_PREFIX, mac).toString());
        }
        return null;
    }

    public boolean deleteOrderId(String mac) {
        if (redisTemplate.opsForHash().hasKey(ORDER_STATUS_PREFIX, mac)) {
            return Boolean.valueOf(redisTemplate.opsForHash().delete(ORDER_STATUS_PREFIX, mac).toString());
        }
        return false;
    }

    /***********************************************************/
    /****************** Weixin 配置相关****************************/
    /***********************************************************/
    public void cacheWxConfig(String wxIdOrId, String jsonObject) {
        if (StringUtils.isEmpty(wxIdOrId) || null == jsonObject)
            return;
        redisTemplate.opsForHash().put(WX_CONFIG_PREFIX, wxIdOrId, jsonObject);
    }

    public String getWxConfig(String wxIdOrId) {
        if (StringUtils.isEmpty(wxIdOrId)) {
            return null;
        }
        Object value = redisTemplate.opsForHash().get(WX_CONFIG_PREFIX, wxIdOrId);
        String result = null;
        if (Objects.nonNull(value)) {
            result = value.toString();
        }
        if (StringUtils.isEmpty(result)) {
            Wrapper<SysUserExt> wrapper = new EntityWrapper<>();
            if (NumberUtils.isDigits(wxIdOrId)) {
                wrapper.eq("sys_user_id", Integer.valueOf(wxIdOrId));
            } else {
                wrapper.eq("wx_id", wxIdOrId);
            }
            SysUserExt ext = sysUserExtService.selectOne(wrapper);
            if (Objects.nonNull(ext)) {
                result = JSONObject.toJSONString(ext);
                cacheWxConfig(ext.getWxId(), result);
                cacheWxConfig(String.valueOf(ext.getSysUserId()), result);
            }
        }

        return result;
    }

    public boolean containWxConfig(String wxIdOrId) {
        if (StringUtils.isEmpty(wxIdOrId))
            return false;
        return redisTemplate.opsForHash().hasKey(WX_CONFIG_PREFIX, wxIdOrId);
    }

    public boolean deleteWxConfig(String wxIdOrId) {
        if(StringUtils.isEmpty(wxIdOrId)) {
            return false;
        }
        if(containWxConfig(wxIdOrId)) {
            return Boolean.valueOf(redisTemplate.opsForHash().delete(WX_CONFIG_PREFIX, wxIdOrId).toString());
        }
        return false;
    }

    /**
     * 手机验证码
     */
    public void cacheMobileCode(String mobile, String code) {
        redisTemplate.opsForValue().set(MOBILE_CODE_PREFIX + mobile, code, 5, TimeUnit.MINUTES);
    }

    public String getMobileCode(String mobile) {
        Object code = redisTemplate.opsForValue().get(MOBILE_CODE_PREFIX + mobile);
        if (code == null) {
            return null;
        }
        return code.toString();
    }

    public void expireMobileCode(String mobile) {
        redisTemplate.delete(MOBILE_CODE_PREFIX + mobile);
    }

    /**
     * 微信卡券API ticket
     */
    public void cacheWxCardAPITicket(String wxAppId, String ticket, Long expires) {
        redisTemplate.opsForValue().set(WX_CARD_API_TICKET_PREFIX + wxAppId, ticket, expires - 600, TimeUnit.SECONDS);
    }

    public String getWxCardAPITicket(String wxAppId) {
        Object value = redisTemplate.opsForValue().get(WX_CARD_API_TICKET_PREFIX + wxAppId);
        if (value == null) {
            return null;
        }
        return value.toString();
    }

    /**
     * 微信卡券详情
     */
    public void cacheWxCardDetail(String wxCardId, JSONObject cardDetail) {
        redisTemplate.opsForValue().set(WX_CARD_DETAIL_PREFIX + wxCardId, cardDetail.toJSONString(), 1, TimeUnit.MINUTES);
    }

    public JSONObject getWxCardDetail(String wxCardId) {
        Object object = redisTemplate.opsForValue().get(WX_CARD_DETAIL_PREFIX + wxCardId);
        if (object == null) {
            return null;
        }
        return JSONObject.parseObject(object.toString());
    }

    public void deleteWxCardDetail(String wxCardId) {
        redisTemplate.delete(WX_CARD_DETAIL_PREFIX + wxCardId);
    }

    /**
     * 博力威充电柜响应控制指令的数据包
     */
    public void cacheBoliweiCabinetCtrlReply(String mac, JSONObject json) {
        json.put("status_time", new Date());
        redisTemplate.opsForHash().put(BOLIWEI_CTRL_REPLY, mac, json.toJSONString());
    }

    public JSONObject getBoliweiCabinetCtrlReply(String mac) {
        String json = (String) redisTemplate.opsForHash().get(BOLIWEI_CTRL_REPLY, mac);
        if (json == null) {
            return null;
        }
        return JSONObject.parseObject(json);
    }

    public void cacheBoliweiCabinetCtrlState(String orderNo, JSONObject jsonObject) {
        redisTemplate.opsForValue().set(BOLIWEI_CTRL_STATE + orderNo, jsonObject.toJSONString(), 600L, TimeUnit.SECONDS);
    }

    public JSONObject getBoliweiCabinetCtrlState(String orderNo) {
        String json = (String) redisTemplate.opsForValue().get(BOLIWEI_CTRL_STATE + orderNo);
        if (StringUtils.isEmpty(json)) {
            return null;
        }
        return JSONObject.parseObject(json);
    }

    public void deleteBoliweiCabinetCtrlState(String orderNo) {
        redisTemplate.delete(BOLIWEI_CTRL_STATE + orderNo);
    }

    public void cacheCabinetCtrlUser(String cabinetMac, Integer userId) {
        if (StringUtils.isEmpty(cabinetMac)||Objects.isNull(userId)){
            return ;
        }
        String defaultUserUsingTime = SysConfigUtils.get(CommonSystemConfig.class).getDefaultUserUsingTime();
        redisTemplate.opsForValue().set(QSHD_CABINET_CTRL_USER + cabinetMac,userId+"", Long.valueOf(defaultUserUsingTime), TimeUnit.SECONDS);
    }

    public String  getcacheCabinetCtrlUser(String cabinetMac) {
        if (StringUtils.isEmpty(cabinetMac)){
            return null;
        }
        Object result =  redisTemplate.opsForValue().get(QSHD_CABINET_CTRL_USER + cabinetMac);
        if (Objects.isNull(result)) {
            return null;
        }
        return result.toString();
    }

    public void deleteCacheCabinetCtrlUser(String cabinetMac) {
        if (StringUtils.isEmpty(cabinetMac)){
            return;
        }
        redisTemplate.delete(QSHD_CABINET_CTRL_USER + cabinetMac);
    }

    public void cacheDoors(String mac, JSONObject jsonObject){
        jsonObject.put("status_time", new Date());
        redisTemplate.opsForHash().put(BOLIWEI_DOOR, mac, jsonObject.toJSONString());
    }

    public JSONObject getDoors(String mac){
        Object o = redisTemplate.opsForHash().get(BOLIWEI_DOOR, mac);
        return o == null ? null : JSONObject.parseObject(o.toString());
    }

    /**
     * 锁
     */

    public <T> T lock(Class objectClass, Object objectId, Callable<T> callable) {
        String resId = generateLockId(objectClass, objectId);
        boolean isLocked = false;
        try {
            if (lock(resId, true)) {
                isLocked = true;
                return callable.call();
            }else {
                logger.error("【Redis】 获取锁失败：{}", resId);
            }
        } catch (Exception e) {
            if(e instanceof SystemException){
                throw (SystemException)e;
            }else if(e instanceof RuntimeException){
                throw (RuntimeException)e;
            }else {
                logger.error("【Redis】 在拿着锁"+resId+"的时候，执行失败", e);
            }
        } finally {
            //解锁
            if (isLocked) {
                try {
                    unlock(resId);
                } catch (Exception e) {
                    logger.error("【Redis】 解除锁"+resId+"失败", e);
                }
            }
        }
        return null;
    }

    public boolean lock(String resId, boolean autoRelease, int expireInSeconds, int forceClearInMinutes) {
        if (expireInSeconds <= 0)
            expireInSeconds = LOCK_AUTO_EXPIRE_TIME_SECOND;
        if (forceClearInMinutes <= 0)
            forceClearInMinutes = LOCK_FORCE_CLEAR_TIME_MINUTE;
        return tryLock(resId, autoRelease, expireInSeconds, forceClearInMinutes, 3);
    }

    public boolean lock(String resId, boolean autoRelease) {
        return lock(resId, autoRelease, LOCK_AUTO_EXPIRE_TIME_SECOND, LOCK_FORCE_CLEAR_TIME_MINUTE);
    }

    private boolean tryLock(String resId, boolean autoRelease, int expireInSeconds, int forceClearInMinutes, int tryTimes) {
        if (tryTimes < 1) return false;
        final String lockId = RandomStringUtils.randomAlphabetic(10);
        return newTryLock(resId, autoRelease, expireInSeconds, forceClearInMinutes, tryTimes, lockId);
    }

    private boolean newTryLock(String resId, boolean autoRelease, int expireInSeconds, int forceClearInMinutes, int tryTimes, final String lockId) {
        final String RESID = resId;
        final int EXPIREINSECONDS = expireInSeconds;
        boolean suc = false;
        if (autoRelease) {
            List<Object> results = (List) redisTemplate.execute(new SessionCallback() {
                @Override
                public Object execute(RedisOperations redisOperations) throws DataAccessException {
                    redisOperations.multi();
                    redisOperations.opsForValue().setIfAbsent(RESID, buildLockValue(lockId));
                    redisOperations.expire(RESID, EXPIREINSECONDS, TimeUnit.SECONDS);
                    return redisOperations.exec();
                }
            });
            if (results.size() != 2) return false;
            suc = (Boolean) results.get(0);
        } else {
            suc = redisTemplate.opsForValue().setIfAbsent(resId, buildLockValue(lockId));
        }
        if (!suc) {
            Object lockVal = redisTemplate.opsForValue().get(resId);
            if (isLockIdExpired(lockVal, forceClearInMinutes)) {
                redisTemplate.delete(resId);
                return tryLock(resId, autoRelease, expireInSeconds, forceClearInMinutes, --tryTimes);
            }
        }
        return suc;
    }

    private static String buildLockValue(String lockId) {
        long timeInMinutes = new Date().getTime();
        timeInMinutes = timeInMinutes / (60 * 1000);
        String lockVal = lockId + "_" + timeInMinutes;
        return lockVal;
    }

    private static boolean isLockIdExpired(Object val, int forceClearInMinutes) {
        String text = getLockValue(val);
        if (text == null) return false;
        String parts[] = text.split("_");
        if (parts.length != 2) return true;
        long timeInMinutes = 0;
        try {
            timeInMinutes = Long.parseLong(parts[1]);
        } catch (NumberFormatException e) {
            logger.warn("redis-lock-id format is wrong!,text is {}", text);
            return true;
        }
        long nowInMinutes = new Date().getTime() / (60 * 1000);
        if (nowInMinutes - timeInMinutes > forceClearInMinutes) { // 10分钟都还没有释放锁，需要强制释放
            return true;
        }
        return false;
    }

    private static String getLockValue(Object val) {
        if (val == null) return null;
        if (!(val instanceof String)) return null;
        String text = (String)val;
        return text;
    }

    /*private boolean isSameLockId(byte src[]) {
        if (src == null) return false;
        if (src.length != LOCK_ID_BYTES.length) return false;
        for (int i = 0; i < LOCK_ID_BYTES.length; i++) {
            if (src[i] != LOCK_ID_BYTES[i]) return false;
        }
        return true;
    }*/

    public boolean unlock(String resId) {
        redisTemplate.delete(resId);
        return true;
    }

    public boolean isLocked(String resId) {
        if (redisTemplate.hasKey(resId))
            return true;
        return false;
    }

    public String generateLockId(Class objectClass, Object objectId){
        return objectClass.getSimpleName() + "_" + objectId.toString();
    }


    /**
     * 短信低电量提醒缓存
     * @author micheal.chen
     * @param orderNo 键
     * @return
     */
    public boolean lowBatteryWarningMsgExpire(String orderNo){
        try {
            if(orderNo!=null){
                redisTemplate.opsForValue().set("lowBatWarnOrderNo"+orderNo,"yes",30L,TimeUnit.MINUTES);

            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    /**
     * auth:micheal
     * @param orderNo
     * @return
     */
    public String getlowBatteryWarningMsgExpire(String orderNo){
        if (StringUtils.isEmpty(orderNo))
            return null;
        Object result = redisTemplate.opsForValue().get("lowBatWarnOrderNo"+orderNo);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    /**
     * 柜子低电池补仓提醒缓存
     * @author micheal.chen
     * @param cabinetMac 键
     * @return
     */
    public boolean cachelowBatteryCabinetMsgExpire(String cabinetMac){
        try {
            if(cabinetMac!=null){
                redisTemplate.opsForValue().set("lowBatWarnCabinet"+cabinetMac,"yes",1L,TimeUnit.HOURS);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     *
     * @param cabinetMac
     * @return
     */
    public String getlowBatteryCabinetMsgExpire(String cabinetMac){
        if (StringUtils.isEmpty(cabinetMac))
            return null;
        Object result = redisTemplate.opsForValue().get("lowBatWarnCabinet"+cabinetMac);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }


    /**
     * 柜子绑定的有效用户数
     * @param sno
     * @param validCount
     */
    public void cacheCabinetBindUserCounts(String sno, Integer validCount) {
        if (StringUtils.isEmpty(sno))
            return;
        redisTemplate.opsForHash().put(BOLIWEI_CABINET_BIND_USER_COUNT, sno , validCount);
    }

    public Integer getCacheCabinetBindUserCounts(String cabinetSno) {
        if (StringUtils.isEmpty(cabinetSno) )
            return null;
        if (redisTemplate.opsForHash().hasKey(BOLIWEI_CABINET_BIND_USER_COUNT, cabinetSno)) {
            Object result=null;
            result=redisTemplate.opsForHash().get(BOLIWEI_CABINET_BIND_USER_COUNT, cabinetSno);
            if (result==null){
                return  null;
            }
            return Integer.valueOf(result.toString());
        }
        return null;
    }

    public void cacheUserPreOrderNumber(String cabinetSno,Integer userId, String preOrderNumer) {
        if (StringUtils.isEmpty(cabinetSno)||StringUtils.isEmpty(preOrderNumer)||Objects.isNull(userId))
            return;
        redisTemplate.opsForHash().put(QSHD_CABINET_PRE_ORDER, cabinetSno+"_"+userId, preOrderNumer);

    }

    public String getCacheUserPreOrderNumber(String cabinetSno,Integer userId) {
        String  result=null;
        if (StringUtils.isEmpty(cabinetSno)||Objects.isNull(userId) ){
            return null;
        }
        if (redisTemplate.opsForHash().hasKey(QSHD_CABINET_PRE_ORDER, cabinetSno+"_"+userId)) {

            result=redisTemplate.opsForHash().get(QSHD_CABINET_PRE_ORDER, cabinetSno+"_"+userId).toString();

        }
        return result;
    }

    public boolean deleteCacheUserPreOrderNumber(String cabinetSno,Integer userId) {
        if (redisTemplate.opsForHash().hasKey(QSHD_CABINET_PRE_ORDER, cabinetSno+"_"+userId)) {
            return Boolean.valueOf(redisTemplate.opsForHash().delete(QSHD_CABINET_PRE_ORDER, cabinetSno+"_"+userId).toString());
        }
        return false;
    }





    /**
     * 定时器开始标记
     * @param cabinetMac
     * @param ctrlNumer
     */
    public void cacheCabinetQueryTimerForOrder(String cabinetMac,String ctrlNumer) {
        if (StringUtils.isEmpty(cabinetMac)||StringUtils.isEmpty(ctrlNumer)){
            return;
        }

        redisTemplate.opsForHash().put(QSHD_TIMER_QUERY, cabinetMac+"_"+ctrlNumer , 1);
    }

    /**
     * 获取定时器
     * @param cabinetMac
     * @param ctrlNumer
     * @return
     */
    public String getCacheCabinetQueryTimerForOrder(String cabinetMac,String ctrlNumer){
        if (StringUtils.isEmpty(cabinetMac)||StringUtils.isEmpty(ctrlNumer))
            return null;
        Object result = redisTemplate.opsForHash().get(QSHD_TIMER_QUERY,cabinetMac+"_"+ctrlNumer);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    /**
     * 删除定时器
     * @param cabinetMac
     * @param ctrlNumer
     * @return
     */
    public boolean deleteCacheCabinetQueryTimerForOrder(String cabinetMac,String ctrlNumer){
        if(StringUtils.isEmpty(cabinetMac)||StringUtils.isEmpty(ctrlNumer)) {
            return  false;
        }
            return Boolean.valueOf(redisTemplate.opsForHash().delete(QSHD_TIMER_QUERY, cabinetMac+"_"+ctrlNumer).toString());

    }

    public boolean deleteDmsBattery(String barCode){
        if(StringUtils.isEmpty(barCode)) {
            return  false;
        }
        return Boolean.valueOf(redisTemplate.opsForHash().delete(DMS_BATTERY_CABINET, barCode).toString());

    }


    public void cacheDmsBatch(String barCode, Integer num){
        if(StringUtils.isEmpty(barCode)){
            return;
        }
        //24小时消除
        String key = DMS_BATCH_NUMBER+barCode;
        redisTemplate.opsForValue().set(key,num.toString(),24 * 60 * 60L, TimeUnit.SECONDS);
    }

    public Integer getDmsBatch(String barCode){
        if(StringUtils.isEmpty(barCode)){
            return null;
        }
        String key = DMS_BATCH_NUMBER+barCode;
        Object result = redisTemplate.opsForValue().get(key);
        if(StringUtils.isEmpty(result)){
            return null;
        }else {
            return Integer.valueOf(result.toString()) == null ? 0:Integer.valueOf(result.toString());
        }
    }



    public boolean deleteCacheDeviceCabinetLowBaterryInfo(String cabinetMac){
        if(StringUtils.isEmpty(cabinetMac)) {
            return  false;
        }
        return Boolean.valueOf(redisTemplate.opsForHash().delete(QSHD_CABINET_LOWBATTERY, cabinetMac).toString());

    }


    //get获取数据，否则不存在返回null
    public String getUserCabinetPinKey(String cabinetMac,String user_id) {
        if (StringUtils.isEmpty(cabinetMac)||StringUtils.isEmpty(user_id)){
            return null;
        }
        Object result = redisTemplate.opsForValue().get(QSHD_CABINET_PIN+cabinetMac+"_"+user_id);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }
    //缓存pin码数据
    public void cacheUserCabinetPinKey(String cabinetMac, String user_id, String pinkey, Long expired) {
        if (StringUtils.isEmpty(cabinetMac) || StringUtils.isEmpty(user_id) || StringUtils.isEmpty(pinkey))
            return;
        redisTemplate.opsForValue().set(QSHD_CABINET_PIN + cabinetMac + "_" + user_id, pinkey, expired, TimeUnit.MINUTES);
    }

    public boolean deleteUserCabinetPinKeyCache(String cabinetMac, String user_id) {
        if (StringUtils.isEmpty(cabinetMac) || StringUtils.isEmpty(user_id)) {
            return false;
        }

        if (redisTemplate.opsForValue().get(QSHD_CABINET_PIN + cabinetMac + "_" + user_id) != null) {
            redisTemplate.delete(QSHD_CABINET_PIN + cabinetMac + "_" + user_id);
            return true;
        }
        return false;
    }


    /**********************缓存生成的借订单，避免多次生成************/
    public void cacheOrderNo(String OrderNo) {
        if (StringUtils.isEmpty(OrderNo)) {
            return;
        }
        redisTemplate.opsForValue().set(OrderNo, OrderNo, 60, TimeUnit.SECONDS);
    }

    public String getcacheOrderNo(String OrderNo) {
        if (StringUtils.isEmpty(OrderNo))
            return null;
        Object result = redisTemplate.opsForValue().get(OrderNo);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    public void deleteCacheOrderNo(String orderNo) {
        if (StringUtils.isEmpty(orderNo)) {
            return;
        }

        redisTemplate.delete(orderNo);
    }

    /**********************缓存生成的日志ID，避免多次生成************/
    public void cacheLogID(String logid) {
        if (StringUtils.isEmpty(logid)) {
            return;
        }
        redisTemplate.opsForValue().set(WARNING_BATTERY_EARLY_LOGID, logid);
    }
    public void deleteLogID() {
        redisTemplate.delete(WARNING_BATTERY_EARLY_LOGID);
    }
    public long getLogID() {
        Object result = redisTemplate.opsForValue().get(WARNING_BATTERY_EARLY_LOGID);
        if (StringUtils.isEmpty(result)) {
            return 0;
        }
        return Long.valueOf(result.toString());
    }
    /**********************缓存URL，避免多次生成************/
    public void cacheSendMsgUrl(String url) {
        if (StringUtils.isEmpty(url)) {
            return;
        }
        redisTemplate.opsForValue().set(WARNING_BATTERY_EARLY_MSGURL, url);
    }
    public void deleteSendMsgUrl() {
        redisTemplate.delete(WARNING_BATTERY_EARLY_MSGURL);
    }
    public String getSendMsgUrl() {
        Object result = redisTemplate.opsForValue().get(WARNING_BATTERY_EARLY_MSGURL);
        if (StringUtils.isEmpty(result)) {
            //String url ="https://dms.qishilidian.com/dms/batteryWarning/warningInfoMsgBattery";
            String url ="https://dms.qishilidian.com/dms/batteryWarning/warningInfoMsgBattery";
            cacheSendMsgUrl(url);
            return url;
        }
        return result.toString();
    }
    /**********************缓存错误列表，避免每次都查询，每小时重新更新一次************/
    public void cacheBatteryErrorMap(String list) {
        redisTemplate.opsForValue().set(WARNING_BATTERY_EARLY_ERRORMAPS, list, 600L, TimeUnit.SECONDS);
    }

    public String getBatteryErrorMap() {
        Object result = redisTemplate.opsForValue().get(WARNING_BATTERY_EARLY_ERRORMAPS );
        if (StringUtils.isEmpty(result)) {
            return null;
        }
        return result.toString();
    }
    /**********************电池预警配置同步缓存************/
    public void cacheWarningEarlyCofig(String key,String jsonObject) {
        if(Objects.isNull(key) || Objects.isNull(jsonObject)){
            return;
        }
        redisTemplate.opsForHash().put(WARNING_BATTERY_EARLY_CONFIG,key, jsonObject);
    }
    public boolean containWarningEarlyCofig(String key) {
        if (StringUtils.isEmpty(key))
            return false;
        return redisTemplate.opsForHash().hasKey(WARNING_BATTERY_EARLY_CONFIG, key);
    }
    public boolean deleteWarningEarlyCofig(String key) {
        if(!StringUtils.isEmpty(key)) {
            if(containWarningEarlyCofig(key)) {
                return Boolean.valueOf(redisTemplate.opsForHash().delete(WARNING_BATTERY_EARLY_CONFIG, key).toString());
            }
        }
        return false;
    }
    public String getWarningEarlyCofig(String key) {
        if (StringUtils.isEmpty(key)) {
            return null;
        }
        if(containWarningEarlyCofig(key)) {
            return redisTemplate.opsForHash().get(WARNING_BATTERY_EARLY_CONFIG, key).toString();
        }
        return null;
    }
}

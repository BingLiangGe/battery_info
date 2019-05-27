package com.gizwits.lease.config;

import com.gizwits.boot.annotation.SysConfig;

/**
 * Config - 通用系统配置
 * <pre>
 *     目前只支持返回值为String的方法，后续再完善
 *     2017/9/7 返回类型可支持更多类型，具体可参考ConvertUtilsBean
 * </pre>
 *
 * @author lilh
 * @date 2017/7/3 19:51
 */
public interface CommonSystemConfig {

    @SysConfig(value = "http://enterpriseapi.gizwits.com", remark = "企业api地址")
    String getEnterpriseApiHost();

    @SysConfig(value = "/v1/products/{0}/access_token", remark = "获取token的uri")
    String getEnterpriseTokenUri();

    @SysConfig(value = "/v1/products/{0}/datapoint", remark = "获取产品数据点的uri")
    String getProductDataPointUri();

    @SysConfig(value = "3", remark = "厂商角色id")
    String getDefaultManufacturerRoleId();

    @SysConfig(value = "4", remark = "运营商角色id")
    Integer getDefaultOperatorRoleId();

    @SysConfig(value = "维护", remark = "维护角色")
    String getMaintenanceRole();

    @SysConfig(value = "9", remark = "维护角色id")
    Integer getMaintenanceRoleId();

    @SysConfig(value = "102", remark = "移动端用户角色id")
    Integer getAppUserRoleId();

    @SysConfig(value = "WEIXIN", remark = "分润支付的类型: WEIXIN;ALIPAY")
    String getShareBenefitPayType();


    @SysConfig(value = "1,2,4,5,16,17", remark = "首页默认显示的项")
    Integer[] getDefaultDisplayPanelItem();

    @SysConfig(value = "device.status.kv,device.online,device.offline,device.attr_fault,device.attr_alert", remark = "发送给机智云的默认事件")
    String getDefaultGizwitsEvent();

    @SysConfig(value = "http://localhost:8090/", remark = "netty服务的地址,用于远程重启netty重连")
    String getNettyHostWithPort();

    @SysConfig(value = "o7zimwuSJVlAAJ4-Arr7r-sIQvMo", remark = "分润单生成成功通知的人openid")
    String getShareBenefitSuccessNotifyOpenids();

    /**
     * 短信平台方案商家选择
     * micheal.chen add
     */
    @SysConfig(value = "1",remark = "1:云片2:鸿联企信通,默认使用云片")
    String getMessagePlatform();

    /**
     * 鸿联企信通 短信模板id
     * micheal.chen add
     */
    @SysConfig(value = "9871", remark = "您的验证码是{txt},如非本人操作，请忽略此条短信!")
    String getHL_MessageCodeTemplateId();

    /**
     * 短信配置
     */
    @SysConfig(value = "【意智云】#app#，您的验证码是#code#。如非本人操作，请忽略本短信。", remark = "短信验证码模板")
    String getMessageCodeTemplate();

    @SysConfig(value = "智慧分享", remark = "短信验证码中的app对应文字")
    String getMessageCodeParamApp();

    @SysConfig(value = "【卡励科技】故障通知，#device#，故障现象：#symptom#，故障时间：#time#，请及时处理。")
    String getMessageDeviceAlarmTemplate();

    @SysConfig(value = "aab30fd313bf3d37e814def81755d99b", remark = "云片APIKey")
    String getMessageApiKey();

    @SysConfig(value = "1934318", remark = "短信验证码的模板ID")
    String getMessageCodeTemplateId();

    @SysConfig(value = "1940172", remark = "故障推送消息模板ID")
    String getMessageDeviceAlarmTemplateId();

    @SysConfig(value = "[0-9A-Z]{10}", remark = "充值卡的正则表达式规则,默认数字和字母长度为10的组合")
    String getUserChargeCardRegexp();

    /**
     * 微信访问的路径
     */
    @SysConfig(value = "http://app.qishiyidian.com", remark = "APP服务器域名")
    String getHostWithContext();

    @SysConfig(value = "http://app.qishiyidian.com", remark = "静态资源访问地址")
    String getStaticResourceHost();

    @SysConfig(value = "/qrcode/wx_mini.jpg", remark = "微信小程序二维码地址")
    String getWxMiniQrcodeUri();

    /** ssss
     * 生成网页端的微信二维码时，需要根据域名来拼接qrcodeAccessUrl
     */
    @SysConfig(value = "/app/wx/init?deviceId=", remark = "二维码指向的路径")
    String getQrcodeAccessUrl();

    @SysConfig(value = "/data/lease/files/qrcode", remark = "二维码存放位置")
    String getQrcodePath();


    @SysConfig(value = "100000", remark = "默认导出的列表大小")
    Integer getDefaultExportSize();

    @SysConfig(value = "/app/scan/init?deviceId=", remark = "微信点击模板消息跳转的页面")
    String getWxAccessUrl();

    @SysConfig(value = " ", remark = "nginx映射和应用的ContextPath路径,主要用户一些URL的回调使用")
    String getNginxSuffixAndContextPath();

    @SysConfig(value = "faff5815fa133b94b68cc213b460b1fd", remark = "高德地图定位MapKey")
    String getGDMapLocationKey();

    @SysConfig(value = "5db620cb851d3026410368a466217c10", remark = "高德地图WebApi接口Key")
    String getGDMapWebApiKey();

    @SysConfig(value = "/app/wx/init", remark = "微信获取Code回调地址")
    String getWxCodeUrlPath();

    @SysConfig(value = " ", remark = "微信支付回调")
    String getWxPayCallBackUrlPath();

    /**
     * 支付宝相关
     */
    @SysConfig(value = "auth_user", remark = "授权获取用户信息范围")
    String getAlipayUserScope();

    @SysConfig(value = "http://lease.iotsdk.com/xiangzhiyun/alipay/userinfo", remark = "支付宝获取Code回调地址")
    String getAlipayCodeUrl();

    @SysConfig(value = "authorization_code", remark = "支付宝授权访问令牌的授权类型")
    String getAlipayGrantType();

    @SysConfig(value = "UTF-8", remark = "支付宝签名编码")
    String getAlipaySignCharset();

    @SysConfig(value = "RSA2", remark = "支付宝签名方式")
    String getAlipaySignType();

    @SysConfig(value = "https://openapi.alipay.com/gateway.do", remark = "支付宝网关入口")
    String getAlipayGetwayUrl();

    /**
     * 头像存放位置
     *
     * @return
     */
    @SysConfig(value = "/data/lease/files/avatar/", remark = "头像存放位置")
    String getAvatarPath();

    @SysConfig(value = "wx8c1052b60933fb8a", remark = "微信公众号APPID")
    String getWxAppId();

    @SysConfig(value = "4fa2b180f8529f3911094ce03366f66a", remark = "微信公众号APPSECRET")
    String getWxAppSecret();

    @SysConfig(value = "欢迎关注设备租赁", remark = "微信公众号关注推送")
    String getWxSubscribeMsg();


    @SysConfig(value = "/home/lease/tomcat-app-3/webapps/ROOT/apiclient_cert.p12", remark = "微信公众号证书")
    String getWxCertDirectoryPath();


    @SysConfig(value = "/data/lease/files/images/", remark = "问题反馈图片路径")
    String getFeedBackImagePath();

    @SysConfig(value = "/data/lease/files/appVersion/", remark = "app版本存放路径")
    String getAppVersionPath();

    @SysConfig(value = "/data/lease/files/work-order/images/", remark = "工单图片路径")
    String getWorkOrderImagePath();

    @SysConfig(value = "/work-order/images/", remark = "工单图片访问地址")
    String getWorkOrderImageURL();

    @SysConfig(value = "/data/lease/files/card/cover/", remark = "卡券封面路径")
    String getCardCoverPath();

    @SysConfig(value = "/card/cover/", remark = "卡券封面地址")
    String getCardCoverURL();


    @SysConfig(value = "欢迎使用卡励空气净化器", remark = "微信公众号欢迎语句")
    String getWxWelcomeMsg();


    @SysConfig(value = "/device_template.xls", remark = "设备导入模板文件")
    String getDefaultDeviceExcelTemplateFile();

    @SysConfig(value = "设备mac,二维码", remark = "模板文件的title")
    String getDefaultDeviceExcelTemplateTitle();

    @SysConfig(value ="/device_export.xls",remark = "gdms设备导入模版文件")
    String getDeviceExportTemplateFile();

    @SysConfig(value = "MAC地址", remark = "gdms设备导入模板文件的title")
    String getDeviceExportTemplateTitle();

    @SysConfig(value = "6", remark = "充值设定的数量")
    Integer getDefaultChargeSettingCount();

    @SysConfig(value = "/mnt/workspace/ifresh/tomcat-app/files/images/afrpic.png", remark = "微信公众号news的图片")
    String getWxNewsPicUrl();

    @SysConfig(value = "http://app.qishiyidian.com/", remark = "微信公众号返回的地址")
    String getWxTipUrl();

    @SysConfig(value = "mzcKEKIYZMCNcJWBLqOOvYo2ywl2RuL5eiIijifNIrE", remark = "微信公众号租赁模版消息id")
    String getWxTipTemplateId();

    @SysConfig(value = "JMJhdUWgC-aRD9LUVoDo2l-DNMQ4TafqeyfxJ9qB_ms", remark = "麻将机CallOut公众号模板ID")
    String getMahjongCallTemplateId();

    @SysConfig(value = "投放点管理,运营商管理,运营商列表", remark = "运营商未开放投放点时不能展示的菜单")
    String getMahjongOperatorAllotNames();

    @SysConfig(value = "xxxxxx", remark = "腾讯AppId")
    String getTencentAppId();

    @SysConfig(value = "true", remark = "第三方登录时是否必须绑定手机号")
    String getThirdPartRegisterWithMobile();

    /**
     * 极光推送配置
     */
    @SysConfig(value = "e1d2fac55a2f80da93cf101b",remark = "极光推送appKey")
    String getJiGuangAppKey();

    @SysConfig(value = "653afb4b9cfff6f6f827af9b",remark = "极光推送appSecret")
    String getjiGuangAppSecret();

    @SysConfig(value = "cee74c709720368d6eadcc68",remark = "极光推送用户端appKey")
    String getJiGuangAppUserKey();

    @SysConfig(value = "aaf037c0afdbb0095a6bd672",remark = "极光推送用户端appSecret")
    String getjiGuangAppUserSecret();

    /**
     * 控制设备
     */
    @SysConfig(value = "5",remark = "设备多久没上报数据，或者上报的状态没有符合预期，则重发指令（单位：秒）")
    Integer getControlTimeOut();
    @SysConfig(value = "3",remark = "重发指令次数")
    Integer getControlTryTimes();
    @SysConfig(value = "3",remark = "同一个设备，连续出现多少次下单后没上报数据，则锁定设备")
    Integer getControlLockTimes();

    /**
     * app微信支付参数
     */
    @SysConfig(value = "wx5ae5cefee2694503", remark = "app微信支付appId")
    String getAppId();

    @SysConfig(value = "2c721971f7a15139dd38058dcf860e4e", remark = "app微信支付appSecret")
    String getAppSecret();

    @SysConfig(value = "1493250352", remark = "app微信支付商户id")
    String getPartnerId();

    @SysConfig(value = "gizwits4icewogizwits4icewo201711", remark = "app微信支付密钥")
    String getPartnerSecret();

    @SysConfig(value = "600",remark = "押金金额")
    Double getDeposit();

    @SysConfig(value = "0",remark = "博力威首次用户赠送天数")
    Integer getBoliweiFirstGiveNum();


    @SysConfig(value = "prod",remark = "prod:正式环境push 到钉钉运维群，test:测试环境push 到测试群")
    String getPushTodingdingType();


    @SysConfig(value = "https://oapi.dingtalk.com/robot/send?access_token=d485d33d3ffa652b33581420b56c3eabd659b6b838f343fd7c758c7f59935d78",remark = "测试推送url")
    String getPushDDForTestUrl();

    @SysConfig(value = "https://oapi.dingtalk.com/robot/send?access_token=9c33f04282b80e8ace3c2243e430f0f952cb7dccd4ebf2181343a06188919bc1",remark = "低电补仓提醒url")
    String getPushDDLowBatteryWarring();

    @SysConfig(value = "https://oapi.dingtalk.com/robot/send?access_token=1d7ce72ca046adb3f1c60381b3f5913c3838a8f6c4cd8938b06cf689b0a97f81",remark = "离线柜子提醒url")
    String getPushDDOffLineCabinetWarring();

    @SysConfig(value = "https://oapi.dingtalk.com/robot/send?access_token=9c33f04282b80e8ace3c2243e430f0f952cb7dccd4ebf2181343a06188919bc1",remark = "受控电池统计url，凌晨三点半")
    String getPushDDControlledBatteryStatistics();

    @SysConfig(value = "https://oapi.dingtalk.com/robot/send?access_token=a70e969137ec29427c4618a50b813bbf5f5b6f9acf8f34f3cb15c36ab2299d15",remark = "7个数据每日/每周统计")
    String getPushDDWeekReportStatistics();


    /**
     * PIN 码换电次数
     * micheal.chen add
     */
    @SysConfig(value = "10",remark = "PIN 码换电次数，默认是10次")
    String getDefaultPinKeyUseCount();

    /**
     * PIN 码缓存失效时间
     * micheal.chen add
     */
    @SysConfig(value = "5",remark = "PIN 码缓存失效时间，默认是5分钟")
    String getDefaultPinKeyExpired();

    /**
     * 用户默认使用柜子，且柜子没有上报借，还结果
     * 用户占用柜子自动释放时间，默认1分钟
     * micheal.chen add
     */
    @SysConfig(value = "60",remark = "且柜子没有上报借，还结果，用户占用柜子自动释放时间，默认60秒")
    String getDefaultUserUsingTime();


    /**
     * 业务后台默认发送指令如果存在时间延迟，设置柜子默认超时参数设置
     * 默认为5s
     * micheal.chen add
     */
    @SysConfig(value = "5",remark = "业务后台默认发送指令如果存在时间延迟，设置柜子默认超时参数设置5s")
    String getDefaultSendTimeOutTime();

    /**
     * 业务后台默认发送指令如果存在时间延迟，设置柜子默认超时参数设置
     * 默认为5s
     * micheal.chen add
     */
    @SysConfig(value = "5",remark = "月卡之间间隔天数，用于统计连续用户")
    Integer getIntervalDay();


    /**
     * 柜子同步业务后台服务器的时间间隔动态设置
     * 默认是24H
     * micheal.chen add
     */
    @SysConfig(value = "24",remark = "柜子同步业务后台服务器的时间间隔，单位小时,默认24H")
    String getDefaultSyncUtcInterval();

    @SysConfig(value = "5", remark = "查询 N 天前依旧为使用中的订单，用于统计电池丢失")
    Integer getBatteryDoubtLoseDay();


    @SysConfig(value = "10", remark = "退款单价（月卡使用小于等于3天）")
    Double getUnitPrice();

    @SysConfig(value = "12", remark = "退款单价（月卡使用大于3天）")
    Double getUnitPrice2();

    @SysConfig(value = "system_qshd_data@qishihuandian.com", remark = "邮箱推送，发件人账户地址")
    String getAuthEmailUserAddres();

    @SysConfig(value = "a97h1WtZW19Q3sEh", remark = "邮箱推送,发件人账户授权码")
    String getAuthEmailUserPassword();

    @SysConfig(value = "/data/fileEmail/files/", remark = "获取邮箱发送附件，读取的目录")
    String getEmailExportXlsPath();

    @SysConfig(value = "{\"web@qishihuandian.com\"}", remark = "邮箱收件人")
    String[] getToEmailAddress();

    @SysConfig(value = "{\"fuzeren@qishihuandian.com\"}", remark = "邮箱抄送人")
    String[] getToCCEmailAddress();

    @SysConfig(value = "{\"wangwei@qishihuandian.com\"}", remark = "邮箱收件人")
    String[] getToOccupyEmailAddress();

    @SysConfig(value = "{\"wangchaohui@qishihuandian.com\"}", remark = "邮箱抄送人")
    String[] getToOccupyCCEmailAddress();

    @SysConfig(value = "{\"wangwei@qishihuandian.com\"}", remark = "邮箱收件人")
    String[] getToLostEmailAddress();

    @SysConfig(value = "{\"wangchaohui@qishihuandian.com\"}", remark = "邮箱抄送人")
    String[] getToLostCCEmailAddress();



    @SysConfig(value = " ", remark = "设置正常下拉框")
    String getReasonOption();

    /**
     * 协议上传的url
     */
    @SysConfig(value = "http://test.qishilidian.com/protocol/", remark = "协议上传的url")
    String getProtocolHostContext();

    /**
     * 上传的协议文件在服务器存放的路径
     */
    @SysConfig(value = "/www/tomcat-8081-backend/webapps/ROOT/protocol/", remark = "上传的协议文件在服务器存放的路径")
    String getProtocolPath();


    @SysConfig(value = "/www/filesimg", remark = "图片上传文件路径")
    String getImgPath();

    @SysConfig(value = "filesimg/",remark = "图片访问路径")
    String getImgVisitPath();



}

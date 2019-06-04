package com.gizwits.lease.util;


import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

public class CommonUtil {

    private static final Logger logger = LoggerFactory.getLogger(CommonUtil.class);

    public static boolean isInvalidJson(String jsonString) {
        try {
            Gson gson = new Gson();
            gson.fromJson(jsonString, Object.class);
            return true;
        } catch (JsonSyntaxException ex) {
            return false;
        }
    }

    public static String to8BitString(String binaryString) {
        int len = binaryString.length();
        for (int i = 0; i < 8 - len; i++) {
            binaryString = "0" + binaryString;
        }
        return binaryString;
    }

    public static byte[] combine2Byte(byte[] bt1, byte[] bt2) {
        byte[] byteResult = new byte[bt1.length + bt2.length];
        System.arraycopy(bt1, 0, byteResult, 0, bt1.length);
        System.arraycopy(bt2, 0, byteResult, bt1.length, bt2.length);
        return byteResult;
    }

    /**
     * Java将Unix时间戳转换成指定格式日期字符串
     *
     * @param timestampString 时间戳 如："1473048265";
     * @param formats         要格式化的格式 默认："yyyy-MM-dd HH:mm:ss";
     * @return 返回结果 如："2016-09-05 16:06:42";
     */
    public static String UnixToDate(String timestampString, String formats) {
        if (StringUtils.isEmpty(formats))
            formats = "yyyy-MM-dd HH:mm:ss";
        Long timestamp = Long.parseLong(timestampString) * 1000;
        return new SimpleDateFormat(formats, Locale.CHINA).format(new Date(timestamp));
    }


    //获取unix时间戳(秒)
    public static int DateToUnixSeconds(Date date) {
        if (null == date) {
            return 0;
        }
        String timestamp = String.valueOf(date.getTime() / 1000);
        return Integer.valueOf(timestamp);
    }

    //使用1字节就可以表示b
    public static String intToHex8(int b) {
        return String.format("%02x", b);//2表示需要两个16进行数
    }

    //需要使用2字节表示b
    public static String intToHex16(int b) {
        return String.format("%04x", b);
    }

    //需要使用4字节表示b
    public static String intToHex32(int b) {
        return String.format("%08x", b);
    }

    public static boolean isNullOrEmpty(String str) {

        if (str == null) {
            return true;
        } else {
            return (StringUtils.isEmpty(str) || StringUtils.isBlank(str));
        }
    }

    public static Integer getAvailableTime(String command) {
        if (org.apache.commons.lang.StringUtils.isBlank(command)) {
            return null;
        }

        try {
            JSONObject tmp = JSONObject.parseObject(command);
            return tmp.getInteger("Available_Time");
        } catch (Exception e) {
            logger.error(command, e);
        }

        return null;
    }

    /**
     * 四舍五入的圆整策略
     * @return
     */
    public static int defaultRoundPolicy() {
        return BigDecimal.ROUND_HALF_UP;
    }

    /**
     * 2个精度的圆整
     * @param value
     * @return
     */
    public static BigDecimal round(BigDecimal value) {
        return round(value, 2);
    }

    /**
     * scale个精度的圆整
     * @param value
     * @param scale
     * @return
     */
    public static BigDecimal round(BigDecimal value, int scale) {
        return value.setScale(scale, defaultRoundPolicy());
    }

    /**
     * scale个精度的圆整
     * @param value
     * @param scale
     * @return
     */
    public static BigDecimal round(double value, int scale) {
        return round(new BigDecimal(value), scale);
    }

    /**
     * 判断value是否为0
     * @param value
     * @return
     */
    public static boolean isZero(BigDecimal value) {
        return value.compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * 判断t是否为null或者空的数组，集合，映射
     * @param t
     * @param <T>
     * @return
     */
    public static <T> boolean isNullOrEmpty(T t) {
        if (t == null) {
            return true;
        }
        if (t.getClass().isArray() && isEmptyArray(t)) {
            return true;
        }
        if (t instanceof Collection && isEmptyCollection((Collection)t)) {
            return true;
        }
        if (t instanceof Map && isEmptyMap((Map)t)) {
            return true;
        }
        return false;
    }

    public static boolean isEmptyCollection(Collection collection) {
        return collection.size() == 0;
    }

    public static boolean isEmptyMap(Map map) {
        return map.size() == 0;
    }

    public static <T> boolean isEmptyArray(T t) {
        if (t == null || !t.getClass().isArray()) {
            throw new IllegalArgumentException("argument is null or not array type.");
        }

        return Array.getLength(t) == 0;
    }
}
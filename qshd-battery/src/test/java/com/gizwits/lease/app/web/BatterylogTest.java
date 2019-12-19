package com.gizwits.lease.app.web;

import com.gizwits.lease.util.CommonUtil;
import com.gizwits.lease.util.TransformUtil;
import org.junit.Test;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: BatterylogTest
 * Author:   fuzball
 * Date:     2019/5/26 12:33
 * Description: ${DESCRIPTION}
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */

public class BatterylogTest {
    @Test
    public void test(){
        String num = CommonUtil.intToHex32(1286);
        System.out.println("s_binary["+num+"]:");
        /*String s_binary = TransformUtil.hexString2binaryString(CommonUtil.intToHex32(Integer.parseInt(num)));
        System.out.println("s_binary["+num+"]:"+s_binary);
        log2(s_binary);
        log(s_binary);*/
    }

    private void log(String s_binary){
        System.out.println("标志位:【Byte0-Bit0 保护IC出错】=>:" + s_binary.substring(31, 32));     //判断01
        System.out.println("标志位:【Byte0-Bit1 电芯掉线】=>:" + s_binary.substring(30, 31));
        System.out.println("标志位:【Byte0-Bit2 电芯不平衡】=>:" + s_binary.substring(29, 30));
        System.out.println("标志位:【Byte0-Bit3 计量出错】=>:" + s_binary.substring(28, 29));
        System.out.println("标志位:【Byte0-Bit4 记录出错】=>:" + s_binary.substring(27, 28));
        System.out.println("标志位:【Byte0-Bit5 时钟出错】=>:" + s_binary.substring(26, 27));
        System.out.println("标志位:【Byte0-Bit6 放电MOS损坏】=>:" + s_binary.substring(25, 26));    //判断02
        System.out.println("标志位:【Byte0-Bit7 充电MOS损坏】=>:" + s_binary.substring(24, 25));    //判断03

        System.out.println("标志位:【Byte1-Bit0 过充错误】=>:" + s_binary.substring(23, 24));
        System.out.println("标志位:【Byte1-Bit1 初级过放】=>:" + s_binary.substring(22, 23));
        System.out.println("标志位:【Byte1-Bit2 二级过放错误】=>:" + s_binary.substring(21, 22));
        System.out.println("标志位:【Byte1-Bit3 初级过流】=>:" + s_binary.substring(20, 21));
        System.out.println("标志位:【Byte1-Bit4 二级过流】=>:" + s_binary.substring(19, 20));
        System.out.println("标志位:【Byte1-Bit5 充电过流】=>:" + s_binary.substring(18, 19));
        System.out.println("标志位:【Byte1-Bit6 软启动失败】=>:" + s_binary.substring(17, 18));
        System.out.println("标志位:【Byte1-Bit7 预充超时警告】=>:" + s_binary.substring(16, 17));

        System.out.println("标志位:【Byte2-Bit0 MOS温度传感器故障】=>:" + s_binary.substring(15, 16));
        System.out.println("标志位:【Byte2-Bit1 电芯温度传感器故障】=>:" + s_binary.substring(14, 15));
        System.out.println("标志位:【Byte2-Bit2 放电过温】=>:" + s_binary.substring(13, 14));
        System.out.println("标志位:【Byte2-Bit3 充电过温】=>:" + s_binary.substring(12, 13));
        System.out.println("标志位:【Byte2-Bit4 放电欠温】=>:" + s_binary.substring(11, 12));
        System.out.println("标志位:【Byte2-Bit5 充电欠温】=>:" + s_binary.substring(10, 11));
        System.out.println("标志位:【Byte2-Bit6 放电MOS过温】=>:" + s_binary.substring(9, 10));
        System.out.println("标志位:【Byte2-Bit7 充电MOS过温】=>:" + s_binary.substring(8, 9));

        System.out.println("标志位:【Byte3-Bit0 软启动电路过温】=>:" + s_binary.substring(7, 8));
        System.out.println("标志位:【Byte3-Bit1 Reserved】=>:" + s_binary.substring(6, 7));
        System.out.println("标志位:【Byte3-Bit2 放电保险损坏】=>:" + s_binary.substring(5, 6));      //判断04
        System.out.println("标志位:【Byte3-Bit3 充电保险损坏】=>:" + s_binary.substring(4, 5));      //判断05
        System.out.println("标志位:【Byte3-Bit4 三级过流】=>:" + s_binary.substring(3, 4));
        System.out.println("标志位:【Byte3-Bit5 四级过流】=>:" + s_binary.substring(2, 3));
        System.out.println("标志位:【Byte3-Bit6 配置错误】=>:" + s_binary.substring(1, 2));
        System.out.println("标志位:【Byte3-Bit7 跌落故障】=>:" + s_binary.substring(0, 1));   //判断06*/
    }

    private void log2(String s_binary){
        String errdesc="无";
        if (s_binary.substring(25, 26).equals("1")) {

            if (s_binary.substring(31, 32).equals("1")) {
                errdesc += "[保护IC出错]";
            }
            if (s_binary.substring(30, 31).equals("1")) {
                errdesc += "[电芯掉线]";
            }
            if (s_binary.substring(25, 26).equals("1")) {
                errdesc += "[放电MOS损坏]";
            }
            if (s_binary.substring(24, 25).equals("1")) {
                errdesc += "[充电MOS损坏]";
            }
            if (s_binary.substring(23, 24).equals("1")) {
                errdesc += "[过充错误]";
            }
            if (s_binary.substring(22, 23).equals("1")) {
                errdesc += "[初级过放]";
            }
            if (s_binary.substring(20, 21).equals("1")) {
                errdesc += "[初级过流]";
            }
            if (s_binary.substring(18, 19).equals("1")) {
                errdesc += "[充电过流]";
            }
            if (s_binary.substring(5, 6).equals("1")) {
                errdesc += "[放电保险损坏]";
            }
            if (s_binary.substring(4, 5).equals("1")) {
                errdesc += "[充电保险损坏]";
            }
            if (s_binary.substring(0, 1).equals("1")) {
                errdesc += "[跌落故障]";
            }
        }
        System.out.println(errdesc);
    }
}

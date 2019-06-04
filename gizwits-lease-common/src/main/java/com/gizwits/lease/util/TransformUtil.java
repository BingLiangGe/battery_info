package com.gizwits.lease.util;

import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TransformUtil {

    /*随机生成字节码*/
    public static String getRandomHexCode() {
        byte[] b = new byte[5];
        Random random = new Random();
        random.nextBytes(b);
        return bytes2HexString(b);
    }

    /*byte数组转换为16进制字符串*/
    public static String bytes2HexString(byte[] byteArray) {
        if (byteArray == null || byteArray.length < 1)
            throw new IllegalArgumentException("this byteArray must not be null or empty");

        final StringBuilder hexString = new StringBuilder();
        for (byte b : byteArray) {
            if ((b & 0xff) < 0x10)
                hexString.append("0");
            hexString.append(Integer.toHexString(0xFF & b));
        }
        return hexString.toString().toLowerCase();
    }

    /* 获得BCC校验码 */
    public static String getBCC(byte[] data) {

        String ret = "";
        byte BCC[] = new byte[1];

        for (byte var : data) {
            BCC[0] = (byte) (BCC[0] ^ var);
        }

        return byte2Hex(BCC[0]);
        /*
        String hex = Integer.toHexString(BCC[0] & 0xFF);

        if (hex.length() == 1) {
            hex = '0' + hex;
        }

        ret += hex.toUpperCase();
        return ret;
        */
    }


    /* 16进制字符串转换为bytes数组 */
    public static byte[] hexStr2Bytes(String hexString) {
        /*
        下面这个坑坑坑。。。。。。。
        String str = "0123456789ABCDEF";
        char[] hexs = hexStr.toCharArray();
        byte[] bytes = new byte[hexStr.length() / 2];
        int n;
        for (int i = 0; i < bytes.length; i++) {
            n = str.indexOf(hexs[2 * i]) * 16;
            n += str.indexOf(hexs[2 * i + 1]);
            bytes[i] = (byte) (n & 0xff);
        }
        return bytes;
        */
        /*正确代码如下*/
        if (hexString == null || hexString.equals("")) {
            return null;
        }
        hexString = hexString.toUpperCase();
        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = (byte) (char2Byte(hexChars[pos]) << 4 | char2Byte(hexChars[pos + 1]));
        }
        return d;
    }

    /*Char转换为byte*/
    private static byte char2Byte(char c) {
        return (byte) "0123456789ABCDEF".indexOf(c);
    }


    /**
     * 字节转十六进制
     *
     * @param b 需要进行转换的byte字节
     * @return 转换后的Hex字符串
     */
    public static String byte2Hex(byte b) {
        String hex = Integer.toHexString(b & 0xFF);
        if (hex.length() < 2) {
            hex = "0" + hex;
        }
        return hex;
    }

    /* 16进制字符串转10进制 */
    public static Integer hexStr2Int(String hexStr) {


        BigInteger bi = new BigInteger(hexStr, 16);
        return bi.intValue();

        //return Integer.parseInt(hexStr, 16);
    }

    /* 字符串转List */
    public static List<Integer> splitStr2List(String seperator, String oriStr) {
        List<Integer> list = new ArrayList<Integer>();
        String[] str_arr = oriStr.split(seperator);
        if (str_arr.length > 0) {
            for (String s : str_arr) {
                if (!s.isEmpty()) {
                    list.add(Integer.parseInt(s));
                }
            }
        }
        return list;
    }

    /*16进制字符串转2进制字符串*/
    public static String hexString2binaryString(String hexString) {
        if (hexString == null || hexString.length() % 2 != 0)
            return null;
        String bString = "", tmp;
        for (int i = 0; i < hexString.length(); i++) {
            tmp = "0000" + Integer.toBinaryString(Integer.parseInt(hexString.substring(i, i + 1), 16));
            bString += tmp.substring(tmp.length() - 4);
        }
        return bString;
    }


    /*2进制字符串转16进制字符串*/
    public static String binaryString2hexString(String bString) {
        if (bString == null || bString.equals("") || bString.length() % 8 != 0)
            return null;
        StringBuffer tmp = new StringBuffer();
        int iTmp = 0;
        for (int i = 0; i < bString.length(); i += 4) {
            iTmp = 0;
            for (int j = 0; j < 4; j++) {
                iTmp += Integer.parseInt(bString.substring(i + j, i + j + 1)) << (4 - j - 1);
            }
            tmp.append(Integer.toHexString(iTmp));
        }
        return tmp.toString();
    }



    /**
     * 十六进制转正负数
     * <p>
     * (2个字节的)
     */
    public static double parseHex4(String num) {
        if (num.length() != 4) {
            throw new NumberFormatException("Wrong length: " + num.length() + ", must be 4.");
        }
        int ret = Integer.parseInt(num, 16);
        ret = ((ret & 0x8000) > 0) ? (ret - 0x10000) : (ret);
        return (double) ret;
    }

    /**
     * 十六进制转正负数
     * <p>
     * (1个字节的)
     */
    public static double parseHex2(String num) {
        if (num.length() != 2) {
            throw new NumberFormatException("Wrong length: " + num.length() + ", must be 2.");
        }
        int ret = Integer.parseInt(num, 16);
        ret = ((ret & 0x80) > 0) ? (ret - 0x100) : (ret);
        return (double) ret;
    }

    /**
     * 十六进制转负数
     * <p>
     * (4个字节的)
     */
    public static double parseHex8(String num) {
        if (num.length() != 8) {


            throw new NumberFormatException("Wrong length: " + num.length() + ", must be 4.");
        }
        BigInteger in = new BigInteger(num, 16);
        return in.doubleValue();
    }

    public static String parseHexStr2Ascii(String hexStr)
    {
        byte[] msg = hexStr2Bytes(hexStr);


        String asciiStr = null;
        try {
            asciiStr = new String(msg, "ISO8859-1");
        } catch (UnsupportedEncodingException e) {
            return null;
        }
        return asciiStr;

    }

}

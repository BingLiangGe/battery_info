package com.gizwits.lease.app.web;

import com.baomidou.mybatisplus.generator.config.DataSourceConfig;
import com.baomidou.mybatisplus.generator.config.converts.MySqlTypeConvert;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;
import com.baomidou.mybatisplus.generator.config.rules.DbType;
import com.gizwits.boot.utils.MpGeneratorUtil;

/**
 * <p>
 * 代码生成器演示
 * </p>
 */
public class MpGenerator {

    /**
     * <p>
     * MySQL 生成演示
     * </p>
     */
    public static void main(String[] args) {
        DataSourceConfig dsc = new DataSourceConfig();
        dsc.setDbType(DbType.MYSQL);
        dsc.setTypeConvert(new MySqlTypeConvert(){
            //自定义数据库表字段类型转换【可选】
            @Override
            public DbColumnType processTypeConvert(String fieldType) {
                return super.processTypeConvert(fieldType);
            }
        });
        dsc.setDriverName("com.mysql.jdbc.Driver");
        dsc.setUsername("root");
        dsc.setPassword("JCLJc3$8dI6#tB");
        dsc.setUrl("jdbc:mysql://47.106.233.47:3306/qshd_battery?characterEncoding=utf8&useSSL=true");

        createCoupon(dsc);
//       createBean(dsc);

        /*String modelOutputStr="E:/webProject/GitLab/qshd_prod/gizwits-lease-model/src/main/java";
        MpGeneratorUtil.createModel(dsc,modelOutputStr,"fuzball","com.gizwits.lease","coupon",null,
                new String[]{"coupon_data"},null);*/


        /*String modelOutputStr="/Users/yehongwei/gizwits/gizwits-lease/gizwits-lease-model/src/main/java";
        MpGeneratorUtil.createModel(dsc,modelOutputStr,"yinhui","com.gizwits.lease","version",null,
                new String[]{"app_version"},null);


        String daoOutputStr = "/Users/yehongwei/gizwits/gizwits-lease/gizwits-lease-dao/src/main/java";
        MpGeneratorUtil.createDao(dsc,daoOutputStr,"yinhui","com.gizwits.lease","version",null,
                new String[]{"app_version"},null);


        String serviceOutputStr = "/Users/yehongwei/gizwits/gizwits-lease/gizwits-lease-service/src/main/java";
        MpGeneratorUtil.createService(dsc,serviceOutputStr,"yinhui","com.gizwits.lease","version",null,
                new String[]{"app_version"},null);*/

        /*String controllerOutputStr = "/webProject/GitLab/qshd_prod/gizwits-lease-backend/src/main/java";
        MpGeneratorUtil.createController(dsc,controllerOutputStr,"fuzball","com.gizwits.lease","device",null,
                new String[]{"battery_doubt_loss"},null);*/


       /*String mapperDir = "/Users/yehongwei/gizwits/gizwits-lease/gizwits-lease-dao/src/main/resources/mapper/";
        MpGeneratorUtil.createMapperXml(dsc,mapperDir, "yinhui","com.gizwits.lease","panel",null,
                new String[]{"personal_panel"},null);*/
    }


    /**
     * 创建优惠券模块
     * @param dsc
     */
    private static void createCoupon(DataSourceConfig dsc) {
        String modelOutputStr = "D:/webProject/GitLab/battery_info/gizwits-lease-model/src/main/java";
        MpGeneratorUtil.createModel(dsc, modelOutputStr, "fuzball", "com.gizwits.lease", "battery_log", null,
                new String[]{"err_maps"}, null);

        String daoOutputStr = "D:/webProject/GitLab/battery_info/gizwits-lease-dao/src/main/java";
        MpGeneratorUtil.createDao(dsc, daoOutputStr, "fuzball", "com.gizwits.lease", "battery_log", null,
                new String[]{"err_maps"}, null);

        String serviceOutputStr = "D:/webProject/GitLab/battery_info/gizwits-lease-service/src/main/java";
        MpGeneratorUtil.createService(dsc, serviceOutputStr, "fuzball", "com.gizwits.lease", "battery_log", null,
                new String[]{"err_maps"}, null);
/*

        String controllerOutputStr = "D:/webProject/GitLab/qshd_batterylog/gizwits-lease-backend/src/main/java";
        MpGeneratorUtil.createController(dsc, controllerOutputStr, "fuzball", "com.gizwits.lease", "stat", null,
                new String[]{"stat_user_day_timepack_card"}, null);
*/

        String mapperOutputDir = "D:/webProject/GitLab/battery_info/gizwits-lease-dao/src/main/resources/mapper/";
        MpGeneratorUtil.createMapperXml(dsc, mapperOutputDir, "fuzball", "com.gizwits.lease", "battery_log", null,
                new String[]{"err_maps"}, null);
    }

}
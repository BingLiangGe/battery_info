package com.gizwits.lease.kafkaconfig;

import com.qshd.util.kafka.QshdKafkaProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: QshdKafkaConfig
 * Author:   fuzball
 * Date:     2019/12/21 14:41
 * Description: kafka配置
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
@Configuration
public class QshdKafkaConfig {
    @Value("${spring.qshd.kafka.servers}")
    private String kafkaServers;

    @Bean("cabinetBatteryLogProducer")
    public QshdKafkaProducer cabinetBatteryLogProducer() {

        return new QshdKafkaProducer(kafkaServers, "CabinetBatteryLog");
    }

    /**
     * 机智云上报，推送kafka的消息
     * @return
     */
    @Bean("cabinetBatteryWarningLogProducer")
    public QshdKafkaProducer cabinetBatteryWarningLogProducer() {

        return new QshdKafkaProducer(kafkaServers, "CabinetBatteryWarningLog");
    }
}

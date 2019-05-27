package com.gizwits.lease;

import com.gizwits.boot.listener.ApplicationListenerReady;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@SpringBootApplication
@EnableAutoConfiguration
@ComponentScan("com.gizwits")
@MapperScan(basePackages = {"com.gizwits.lease.*.dao"})
@EnableAsync
public class BatteryApplication extends SpringBootServletInitializer {

    protected final static Logger logger = LoggerFactory.getLogger(BatteryApplication.class);

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(BatteryApplication.class);
        app.addListeners(new ApplicationListenerReady());
        app.setBannerMode(Banner.Mode.OFF);
        app.run(args);
        logger.info("启动成功");
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(BatteryApplication.class);
    }
}
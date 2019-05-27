package com.gizwits.lease.util;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import com.gizwits.lease.constant.OrderStatus;

@Component
public class EventUtil implements ApplicationContextAware {
	private static ApplicationContext context;

	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		context = applicationContext;
	}

	public static ApplicationContext getApplicationContext() {
		return context;
	}

	//	public void publish(String sno, EventDeviceStatusTypeEnum type, DeviceStatusEnum status, String remark) {
	//		context.publishEvent(new EventDeviceStatusChange(new DeviceStatusEvt(sno, type, status, remark)));
	//    }

}
package com.souvik.portfolio_backend.config;

import org.springframework.context.annotation.*;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class NotificationConfig {
	@Bean("portfolioNotificationExecutor")
	public ThreadPoolTaskExecutor notificationExecutor() {
		var e = new ThreadPoolTaskExecutor();
		e.setCorePoolSize(1);
		e.setMaxPoolSize(2);
		e.setQueueCapacity(30);
		e.setThreadNamePrefix("portfolio-mail-");
		e.setWaitForTasksToCompleteOnShutdown(true);
		e.setAwaitTerminationSeconds(10);
		return e;
	}
}

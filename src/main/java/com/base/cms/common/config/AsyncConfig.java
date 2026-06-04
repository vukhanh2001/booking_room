package com.base.cms.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Cấu hình một thread pool để xử lý các tác vụ bất đồng bộ.
     * Việc có một pool riêng giúp các tác vụ không đồng bộ (như các DB queries lúc login)
     * không làm ảnh hưởng đến pool xử lý request web chính của ứng dụng.
     * @return TaskExecutor bean.
     */
    @Bean(name = "taskExecutor")
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // Các giá trị này nên được tinh chỉnh cho phù hợp với tải thực tế của ứng dụng
        executor.setCorePoolSize(5);   // Số luồng cơ bản trong pool
        executor.setMaxPoolSize(10);  // Số luồng tối đa có thể tạo
        executor.setQueueCapacity(25); // Kích thước hàng đợi trước khi từ chối tác vụ
        executor.setThreadNamePrefix("AuthUser-"); // Đặt tiền tố cho tên luồng để dễ dàng theo dõi và debug
        executor.initialize();
        return executor;
    }
}

package com.nexuscore.infrastructure.config;

import com.nexuscore.domain.service.RuleEvaluationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.Executors;

/**
 * Java 21 Virtual Threads configuration.
 *
 * Virtual Threads (Project Loom) allow us to handle thousands of concurrent
 * HTTP requests without blocking platform threads — crucial for I/O-bound
 * workloads like database queries and SSE connections.
 *
 * With Spring Boot 3.2+, simply set spring.threads.virtual.enabled=true in
 * application.yml. This bean provides additional fine-grained config.
 */
@Configuration
public class VirtualThreadConfig implements WebMvcConfigurer {

    /**
     * Configure Spring MVC async support with a virtual-thread-based executor.
     * This powers SSE streams on Virtual Threads instead of blocking platform threads.
     */
    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        configurer.setTaskExecutor(new org.springframework.core.task.SimpleAsyncTaskExecutor(
                Thread.ofVirtual().factory()
        ));
    }

    /**
     * Domain service bean — instantiated here since it has no Spring dependencies.
     */
    @Bean
    public RuleEvaluationService ruleEvaluationService() {
        return new RuleEvaluationService();
    }
}

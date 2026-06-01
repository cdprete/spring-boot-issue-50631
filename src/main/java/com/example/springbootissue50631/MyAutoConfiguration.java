package com.example.springbootissue50631;

import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.health.autoconfigure.contributor.ConditionalOnEnabledHealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

import static com.example.springbootissue50631.MyAutoConfiguration.*;
import static org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type.REACTIVE;
import static org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type.SERVLET;

@AutoConfiguration
@ConditionalOnAvailableEndpoint(HealthEndpoint.class)
@ConditionalOnEnabledHealthIndicator(HEALTH_INDICATOR_NAME)
@ConditionalOnProperty(prefix = PREFIX, name = URL_PROPERTY_NAME)
public class MyAutoConfiguration {
    private static final String BEAN_NAME = "myBean";

    public static final String HEALTH_INDICATOR_NAME = "foo";
    static final String URL_PROPERTY_NAME = "url";
    static final String PREFIX = "management.health." + HEALTH_INDICATOR_NAME;

    @Bean
    @PingResource
    @ConditionalOnMissingBean(value = HealthErrorHandler.class, annotation = PingResource.class)
    public HealthErrorHandler healthErrorHandler() {
        return HealthErrorHandler.DEFAULT;
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(WebClient.class)
    @ConditionalOnWebApplication(type = REACTIVE)
    public static class ReactiveAutoConfiguration {
        @Validated
        @Bean(BEAN_NAME)
        @ConditionalOnMissingBean
        public MyReactiveBean reactiveBean(@PingResource Retry retry, @PingResource HealthErrorHandler healthErrorHandler) {
            return new MyReactiveBean(retry, healthErrorHandler);
        }

        @Bean
        @PingResource
        @ConditionalOnMissingBean(value = Retry.class, annotation = PingResource.class)
        public Retry fallbackRetry() {
            return Retry.backoff(3, java.time.Duration.ofMillis(100));
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(RestClient.class)
    @ConditionalOnWebApplication(type = SERVLET)
    public static class ServletAutoConfiguration {
        @Validated
        @Bean(BEAN_NAME)
        @ConditionalOnMissingBean
        public MyServletBean servletBean(@PingResource RetryTemplate retryTemplate, @PingResource HealthErrorHandler healthErrorHandler) {
            return new MyServletBean(retryTemplate, healthErrorHandler);
        }

        @Bean
        @PingResource
        @ConditionalOnMissingBean(value = RetryTemplate.class, annotation = PingResource.class)
        public RetryTemplate fallbackRetryTemplate() {
            return new RetryTemplate(RetryPolicy.withDefaults());
        }
    }
}


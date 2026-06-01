package com.example.springbootissue50631;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.AutowireCandidateQualifier;
import org.springframework.boot.test.context.assertj.AssertableReactiveWebApplicationContext;
import org.springframework.boot.test.context.assertj.AssertableWebApplicationContext;
import org.springframework.boot.test.context.runner.AbstractApplicationContextRunner;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.context.reactive.ConfigurableReactiveWebApplicationContext;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.web.context.ConfigurableWebApplicationContext;
import reactor.util.retry.Retry;

import static com.example.springbootissue50631.MyAutoConfiguration.PREFIX;
import static com.example.springbootissue50631.MyAutoConfiguration.URL_PROPERTY_NAME;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class MyAutoConfigurationTest {
    @Nested
    class ServletAutoConfigurationTest extends UnitTest<MyServletBean> {
        ServletAutoConfigurationTest() {
            super(MyServletBean.class);
        }

        @Override
        AbstractApplicationContextRunner<WebApplicationContextRunner, ConfigurableWebApplicationContext, AssertableWebApplicationContext> getContextRunner() {
            return new WebApplicationContextRunner();
        }

        @Test
        public void shouldUseRetryTemplateComingFromTheUser() {
            // given
            RetryTemplate retryTemplate = new RetryTemplate(RetryPolicy.withDefaults());
            var contextRunner =
                    getInitializedContextRunner()
                            .withBean(RetryTemplate.class, () -> retryTemplate, UnitTest::markAsPingResource)
                            .withPropertyValues(FULL_HEALTH_INDICATOR_PROPERTY_ENABLED, FULL_URL_PROPERTY);

            // when
            contextRunner.run(context -> {
                // then
                assertThat(context).hasSingleBean(beanClass);
                assertThat(context).getBean(beanClass).extracting("retryTemplate").isSameAs(retryTemplate);
            });
        }
    }

    @Nested
    class ReactiveAutoConfigurationTest extends UnitTest<MyReactiveBean> {
        ReactiveAutoConfigurationTest() {
            super(MyReactiveBean.class);
        }

        @Override
        AbstractApplicationContextRunner<ReactiveWebApplicationContextRunner, ConfigurableReactiveWebApplicationContext, AssertableReactiveWebApplicationContext> getContextRunner() {
            return new ReactiveWebApplicationContextRunner();
        }

        @Test
        public void shouldUseRetryComingFromTheUser() {
            // given
            Retry userRetry = Retry.indefinitely();
            Retry contextRetry = Retry.max(1);
            var contextRunner =
                    getInitializedContextRunner()
                            .withBean("userRetry", Retry.class, () -> userRetry, UnitTest::markAsPingResource)
                            .withBean("contextRetry", Retry.class, () -> contextRetry)
                            .withPropertyValues(FULL_HEALTH_INDICATOR_PROPERTY_ENABLED, FULL_URL_PROPERTY);

            // when
            contextRunner.run(context -> {
                // then
                assertThat(context).hasSingleBean(beanClass);
                assertThat(context).getBean(beanClass).extracting("retry").isSameAs(userRetry);
            });
        }
    }

    abstract static class UnitTest<H> {
        private static final String FULL_HEALTH_INDICATOR_PROPERTY_NAME = PREFIX + ".enabled";
        protected static final String FULL_HEALTH_INDICATOR_PROPERTY_ENABLED = FULL_HEALTH_INDICATOR_PROPERTY_NAME + "=true";

        protected static final String FULL_URL_PROPERTY = PREFIX + "." + URL_PROPERTY_NAME + "=http://test.com";

        protected final Class<H> beanClass;

        UnitTest(Class<H> beanClass) {
            this.beanClass = beanClass;
        }

        @Test
        public void shouldCreateTheBean() {
            // given
            var contextRunner = getInitializedContextRunner().withPropertyValues(FULL_HEALTH_INDICATOR_PROPERTY_ENABLED, FULL_URL_PROPERTY);

            // when
            contextRunner.run(context -> {
                // then
                assertThat(context).hasSingleBean(beanClass);
            });
        }

        @Test
        public void shouldUseHealthErrorHandlerComingFromTheUser() {
            // given
            HealthErrorHandler healthErrorHandler = (_, builder) -> builder.build();
            var contextRunner =
                    getInitializedContextRunner()
                            .withBean(HealthErrorHandler.class, () -> healthErrorHandler, UnitTest::markAsPingResource)
                            .withPropertyValues(FULL_HEALTH_INDICATOR_PROPERTY_ENABLED, FULL_URL_PROPERTY);

            // when
            contextRunner.run(context -> {
                // then
                assertThat(context).hasSingleBean(HealthErrorHandler.class);
                assertThat(context).getBean(HealthErrorHandler.class).isSameAs(healthErrorHandler);
            });
        }

        abstract AbstractApplicationContextRunner<?, ?, ?> getContextRunner();

        protected AbstractApplicationContextRunner<?, ?, ?> getInitializedContextRunner() {
            return getContextRunner().withUserConfiguration(MyAutoConfiguration.class);
        }

        protected static void markAsPingResource(BeanDefinition beanDefinition) {
            ((AbstractBeanDefinition) beanDefinition).addQualifier(new AutowireCandidateQualifier(PingResource.class));
        }
    }
}

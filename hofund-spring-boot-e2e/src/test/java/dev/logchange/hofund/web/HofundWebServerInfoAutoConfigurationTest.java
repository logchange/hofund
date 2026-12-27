package dev.logchange.hofund.web;

import dev.logchange.hofund.info.HofundInfoMeter;
import dev.logchange.hofund.info.springboot.autoconfigure.HofundInfoAutoConfiguration;
import dev.logchange.hofund.web.springboot.autoconfigure.HofundWebServerInfoAutoConfiguration;
import org.apache.catalina.util.ServerInfo;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class HofundWebServerInfoAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withPropertyValues("hofund.info.application.name=test", "hofund.info.application.version=1.0.0")
            .withConfiguration(AutoConfigurations.of(HofundInfoAutoConfiguration.class, HofundWebServerInfoAutoConfiguration.class));

    private final ApplicationContextRunner runnerWithoutTomcat = runner
            .withClassLoader(new FilteredClassLoader(ServerInfo.class));

    @Test
    void shouldStartWithoutWebServerMetricWhenThereIsNoTomcat() {
        runnerWithoutTomcat.run(context -> assertThat(context)
                .hasNotFailed()
                .hasSingleBean(HofundInfoMeter.class)
                .doesNotHaveBean(HofundWebServerInfoMeter.class));
    }

    @Test
    void shouldCreateWebServerMetricWhenThereIsTomcat() {
        runner.run(context -> assertThat(context)
                .hasNotFailed()
                .hasSingleBean(HofundWebServerInfoMeter.class));
    }

    @Test
    void shouldUseProviderFromApplicationInsteadOfTomcatOne() {
        runner
                .withUserConfiguration(CustomProviderConfiguration.class)
                .run(context -> {
                    assertThat(context).hasNotFailed().hasSingleBean(HofundWebServerInfoMeter.class);
                    assertThat(context.getBean(HofundWebServerInfoProvider.class).get().getName()).isEqualTo("Custom");
                });
    }

    @Test
    void shouldUseProviderFromApplicationWhenThereIsNoTomcat() {
        runnerWithoutTomcat
                .withUserConfiguration(CustomProviderConfiguration.class)
                .run(context -> assertThat(context)
                        .hasNotFailed()
                        .hasSingleBean(HofundWebServerInfoMeter.class));
    }

    @Test
    void shouldUseProviderFromAnotherAutoConfigurationWhenThereIsNoTomcat() {
        runnerWithoutTomcat
                .withConfiguration(AutoConfigurations.of(CustomProviderAutoConfiguration.class))
                .run(context -> assertThat(context)
                        .hasNotFailed()
                        .hasSingleBean(HofundWebServerInfoMeter.class));
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomProviderConfiguration {

        @Bean
        HofundWebServerInfoProvider customProvider() {
            return () -> HofundWebServerInfo.create("Custom", "1.0.0");
        }
    }

    // The default order is 0, so hofund sees this provider only when its own auto-configuration is processed last
    @Configuration(proxyBeanMethods = false)
    @AutoConfigureOrder(1)
    static class CustomProviderAutoConfiguration extends CustomProviderConfiguration {
    }
}

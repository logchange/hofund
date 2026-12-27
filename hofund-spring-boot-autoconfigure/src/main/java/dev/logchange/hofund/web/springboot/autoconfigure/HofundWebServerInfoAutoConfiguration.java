package dev.logchange.hofund.web.springboot.autoconfigure;

import dev.logchange.hofund.web.HofundWebServerInfo;
import dev.logchange.hofund.web.HofundWebServerInfoMeter;
import dev.logchange.hofund.web.HofundWebServerInfoProvider;
import org.apache.catalina.util.ServerInfo;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.micrometer.metrics.autoconfigure.export.ConditionalOnEnabledMetricsExport;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration(proxyBeanMethods = false)
@ConditionalOnEnabledMetricsExport(value="prometheus")
@ConditionalOnProperty(name = "hofund.enabled", havingValue = "true", matchIfMissing = true)
@AutoConfigureOrder(Ordered.LOWEST_PRECEDENCE) // @ConditionalOnBean has to see providers from other auto-configurations
public class HofundWebServerInfoAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(HofundWebServerInfoProvider.class)
    public HofundWebServerInfoMeter hofundWebServerInfoMeter(HofundWebServerInfoProvider provider) {
        return new HofundWebServerInfoMeter(provider);
    }

    // Nested, so that it is processed before the condition on the meter above
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(ServerInfo.class)
    static class TomcatConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public HofundWebServerInfoProvider tomcatHofundWebServerInfoProvider() {
            return () -> HofundWebServerInfo.create("Apache Tomcat", ServerInfo.getServerNumber());
        }
    }

}

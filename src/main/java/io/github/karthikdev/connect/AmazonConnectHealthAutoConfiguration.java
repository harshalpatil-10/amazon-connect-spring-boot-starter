package io.github.karthikdev.connect;

import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import software.amazon.awssdk.services.connect.ConnectClient;

/**
 * Optional Actuator integration for Amazon Connect health.
 */
@AutoConfiguration
@AutoConfigureAfter(AmazonConnectAutoConfiguration.class)
@ConditionalOnClass(HealthIndicator.class)
@ConditionalOnBean(ConnectClient.class)
class AmazonConnectHealthAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "amazonConnectHealthIndicator")
    AmazonConnectHealthIndicator amazonConnectHealthIndicator(
            ConnectClient connectClient,
            AmazonConnectProperties properties
    ) {
        return new AmazonConnectHealthIndicator(connectClient, properties);
    }
}

package io.github.karthikdev.connect;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.http.apache.ApacheHttpClient;
import software.amazon.awssdk.http.nio.netty.NettyNioAsyncHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.regions.providers.DefaultAwsRegionProviderChain;
import software.amazon.awssdk.services.connect.ConnectAsyncClient;
import software.amazon.awssdk.services.connect.ConnectAsyncClientBuilder;
import software.amazon.awssdk.services.connect.ConnectClient;
import software.amazon.awssdk.services.connect.ConnectClientBuilder;

/**
 * Auto-configuration for Amazon Connect SDK clients and starter services.
 */
@AutoConfiguration
@ConditionalOnClass(ConnectClient.class)
@ConditionalOnProperty(prefix = "amazon.connect", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(AmazonConnectProperties.class)
public class AmazonConnectAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AwsCredentialsProvider amazonConnectCredentialsProvider() {
        return DefaultCredentialsProvider.builder().build();
    }

    @Bean
    @ConditionalOnMissingBean
    public ConnectClient amazonConnectClient(
            AmazonConnectProperties properties,
            AwsCredentialsProvider credentialsProvider
    ) {
        ConnectClientBuilderCustomizer customizer = new ConnectClientBuilderCustomizer(properties, credentialsProvider);
        return customizer.syncBuilder().build();
    }

    @Bean
    @ConditionalOnMissingBean
    public ConnectAsyncClient amazonConnectAsyncClient(
            AmazonConnectProperties properties,
            AwsCredentialsProvider credentialsProvider
    ) {
        ConnectClientBuilderCustomizer customizer = new ConnectClientBuilderCustomizer(properties, credentialsProvider);
        return customizer.asyncBuilder().build();
    }

    @Bean
    @ConditionalOnMissingBean
    public ConnectContactService connectContactService(ConnectClient connectClient, AmazonConnectProperties properties) {
        return new ConnectContactService(connectClient, properties);
    }

    private static final class ConnectClientBuilderCustomizer {

        private final AmazonConnectProperties properties;

        private final AwsCredentialsProvider credentialsProvider;

        private ConnectClientBuilderCustomizer(
                AmazonConnectProperties properties,
                AwsCredentialsProvider credentialsProvider
        ) {
            this.properties = properties;
            this.credentialsProvider = credentialsProvider;
        }

        private ConnectClientBuilder syncBuilder() {
            ConnectClientBuilder builder = ConnectClient.builder()
                    .credentialsProvider(credentialsProvider)
                    .overrideConfiguration(overrideConfiguration())
                    .httpClientBuilder(ApacheHttpClient.builder()
                            .connectionTimeout(properties.getConnectTimeout())
                            .socketTimeout(properties.getReadTimeout()));
            applySharedConfiguration(builder);
            return builder;
        }

        private ConnectAsyncClientBuilder asyncBuilder() {
            ConnectAsyncClientBuilder builder = ConnectAsyncClient.builder()
                    .credentialsProvider(credentialsProvider)
                    .overrideConfiguration(overrideConfiguration())
                    .httpClientBuilder(NettyNioAsyncHttpClient.builder()
                            .connectionTimeout(properties.getConnectTimeout())
                            .readTimeout(properties.getReadTimeout()));
            applySharedConfiguration(builder);
            return builder;
        }

        private ClientOverrideConfiguration overrideConfiguration() {
            return ClientOverrideConfiguration.builder()
                    .apiCallTimeout(properties.getApiCallTimeout())
                    .apiCallAttemptTimeout(properties.getApiCallAttemptTimeout())
                    .build();
        }

        private void applySharedConfiguration(software.amazon.awssdk.awscore.client.builder.AwsClientBuilder<?, ?> builder) {
            if (properties.getRegion() != null && !properties.getRegion().isBlank()) {
                builder.region(Region.of(properties.getRegion()));
            } else {
                builder.region(DefaultAwsRegionProviderChain.builder().build().getRegion());
            }
            if (properties.getEndpointOverride() != null) {
                builder.endpointOverride(properties.getEndpointOverride());
            }
        }
    }
}

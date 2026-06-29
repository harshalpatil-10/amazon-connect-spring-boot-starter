package io.github.karthikdev.connect;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.services.connect.ConnectAsyncClient;
import software.amazon.awssdk.services.connect.ConnectClient;

import static org.assertj.core.api.Assertions.assertThat;

class AmazonConnectAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    AmazonConnectAutoConfiguration.class,
                    AmazonConnectHealthAutoConfiguration.class))
            .withBean(AwsCredentialsProvider.class, () -> StaticCredentialsProvider.create(
                    AwsBasicCredentials.create("test-access-key", "test-secret-key")))
            .withPropertyValues(
                    "amazon.connect.region=us-east-1",
                    "amazon.connect.instance-id=test-instance");

    @Test
    void registersConnectClientsAndService() {
        contextRunner.run(context -> assertThat(context)
                .hasSingleBean(ConnectClient.class)
                .hasSingleBean(ConnectAsyncClient.class)
                .hasSingleBean(ConnectContactService.class)
                .hasSingleBean(AmazonConnectHealthIndicator.class));
    }

    @Test
    void backsOffWhenUserProvidesConnectClient() {
        contextRunner
                .withBean(ConnectClient.class, () -> ConnectClient.builder()
                        .credentialsProvider(StaticCredentialsProvider.create(
                                AwsBasicCredentials.create("custom-access-key", "custom-secret-key")))
                        .region(software.amazon.awssdk.regions.Region.US_EAST_1)
                        .build())
                .run(context -> assertThat(context).hasSingleBean(ConnectClient.class));
    }

    @Test
    void disablesAutoConfigurationWithProperty() {
        contextRunner
                .withPropertyValues("amazon.connect.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(ConnectClient.class));
    }
}

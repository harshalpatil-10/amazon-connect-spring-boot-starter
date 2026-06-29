package io.github.karthikdev.connect;

import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Status;

import software.amazon.awssdk.services.connect.ConnectClient;
import software.amazon.awssdk.services.connect.model.DescribeInstanceRequest;
import software.amazon.awssdk.services.connect.model.DescribeInstanceResponse;
import software.amazon.awssdk.services.connect.model.Instance;
import software.amazon.awssdk.services.connect.model.InstanceStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AmazonConnectHealthIndicatorTest {

    private final ConnectClient connectClient = mock(ConnectClient.class);

    private final AmazonConnectProperties properties = new AmazonConnectProperties();

    @Test
    void returnsUnknownWhenInstanceIdIsMissing() {
        AmazonConnectHealthIndicator indicator = new AmazonConnectHealthIndicator(connectClient, properties);

        assertThat(indicator.health().getStatus()).isEqualTo(Status.UNKNOWN);
    }

    @Test
    void returnsUpWhenDescribeInstanceSucceeds() {
        properties.setInstanceId("instance-1");
        when(connectClient.describeInstance(any(DescribeInstanceRequest.class))).thenReturn(DescribeInstanceResponse.builder()
                .instance(Instance.builder().instanceStatus(InstanceStatus.ACTIVE).build())
                .build());
        AmazonConnectHealthIndicator indicator = new AmazonConnectHealthIndicator(connectClient, properties);

        assertThat(indicator.health().getStatus()).isEqualTo(Status.UP);
        assertThat(indicator.health().getDetails()).containsEntry("instanceStatus", "ACTIVE");
    }
}

package io.github.karthikdev.connect;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.util.StringUtils;

import software.amazon.awssdk.services.connect.ConnectClient;
import software.amazon.awssdk.services.connect.model.ConnectException;
import software.amazon.awssdk.services.connect.model.DescribeInstanceRequest;
import software.amazon.awssdk.services.connect.model.DescribeInstanceResponse;

/**
 * Actuator health indicator backed by Amazon Connect's DescribeInstance API.
 */
public class AmazonConnectHealthIndicator implements HealthIndicator {

    private final ConnectClient connectClient;

    private final AmazonConnectProperties properties;

    public AmazonConnectHealthIndicator(ConnectClient connectClient, AmazonConnectProperties properties) {
        this.connectClient = connectClient;
        this.properties = properties;
    }

    @Override
    public Health health() {
        if (!StringUtils.hasText(properties.getInstanceId())) {
            return Health.unknown()
                    .withDetail("reason", "amazon.connect.instance-id is not configured")
                    .build();
        }

        try {
            DescribeInstanceResponse response = connectClient.describeInstance(DescribeInstanceRequest.builder()
                    .instanceId(properties.getInstanceId())
                    .build());
            String status = response.instance() == null ? "unknown" : response.instance().instanceStatusAsString();
            return Health.up()
                    .withDetail("instanceId", properties.getInstanceId())
                    .withDetail("instanceStatus", status)
                    .build();
        } catch (ConnectException ex) {
            return Health.down(ex)
                    .withDetail("instanceId", properties.getInstanceId())
                    .withDetail("awsErrorCode", ex.awsErrorDetails() == null ? null : ex.awsErrorDetails().errorCode())
                    .build();
        } catch (RuntimeException ex) {
            return Health.down(ex)
                    .withDetail("instanceId", properties.getInstanceId())
                    .build();
        }
    }
}

package io.github.karthikdev.connect;

import java.net.URI;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Amazon Connect client auto-configuration.
 */
@ConfigurationProperties(prefix = "amazon.connect")
public class AmazonConnectProperties {

    /**
     * Enables Amazon Connect auto-configuration.
     */
    private boolean enabled = true;

    /**
     * AWS region used for Amazon Connect clients. When unset, the AWS SDK default
     * region provider chain is used.
     */
    private String region;

    /**
     * Amazon Connect instance identifier used by health checks and service helpers.
     */
    private String instanceId;

    /**
     * Amazon Connect instance ARN used by metrics APIs that require resource ARNs.
     */
    private String instanceArn;

    /**
     * Optional endpoint override, primarily useful for SDK-level testing.
     */
    private URI endpointOverride;

    /**
     * Connection timeout for the synchronous HTTP client.
     */
    private Duration connectTimeout = Duration.ofSeconds(2);

    /**
     * Socket/read timeout for the synchronous HTTP client.
     */
    private Duration readTimeout = Duration.ofSeconds(10);

    /**
     * API call timeout applied to both sync and async clients.
     */
    private Duration apiCallTimeout = Duration.ofSeconds(30);

    /**
     * API call attempt timeout applied to both sync and async clients.
     */
    private Duration apiCallAttemptTimeout = Duration.ofSeconds(10);

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    public String getInstanceArn() {
        return instanceArn;
    }

    public void setInstanceArn(String instanceArn) {
        this.instanceArn = instanceArn;
    }

    public URI getEndpointOverride() {
        return endpointOverride;
    }

    public void setEndpointOverride(URI endpointOverride) {
        this.endpointOverride = endpointOverride;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Duration getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
    }

    public Duration getApiCallTimeout() {
        return apiCallTimeout;
    }

    public void setApiCallTimeout(Duration apiCallTimeout) {
        this.apiCallTimeout = apiCallTimeout;
    }

    public Duration getApiCallAttemptTimeout() {
        return apiCallAttemptTimeout;
    }

    public void setApiCallAttemptTimeout(Duration apiCallAttemptTimeout) {
        this.apiCallAttemptTimeout = apiCallAttemptTimeout;
    }
}

# Amazon Connect Spring Boot Starter

Spring Boot auto-configuration and small service helpers for Amazon Connect.

Spring Cloud AWS ships starters for many AWS services, but not Amazon Connect. This starter fills that gap with native Spring Boot conventions:

- `@ConfigurationProperties` under `amazon.connect`
- conditional `ConnectClient` and `ConnectAsyncClient` beans
- optional Actuator `HealthIndicator`
- a thin `ConnectContactService` for common contact-center operations

## Installation

```xml
<dependency>
  <groupId>io.github.karthik-dev</groupId>
  <artifactId>amazon-connect-spring-boot-starter</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```
## Compatibility

This starter targets **Spring Boot 3.x** and uses the **Jakarta EE (`jakarta.*`)** namespace introduced with Spring Boot 3.
The project currently declares **Spring Boot 3.3.7** as its parent version in the build configuration. and is intended for Spring Boot 3 applications. It is not compatible with Spring Boot 2.x, which uses the legacy `javax.*` namespace.

## Configuration

```yaml
amazon:
  connect:
    enabled: true
    region: us-east-1
    instance-id: 00000000-0000-0000-0000-000000000000
    instance-arn: arn:aws:connect:us-east-1:123456789012:instance/00000000-0000-0000-0000-000000000000
    connect-timeout: 2s
    read-timeout: 10s
```

The AWS SDK default credentials provider chain is used unless you supply your own `AwsCredentialsProvider` bean.

## Usage

```java
@Service
class Dialer {
    private final ConnectContactService connectContactService;

    Dialer(ConnectContactService connectContactService) {
        this.connectContactService = connectContactService;
    }

    void callCustomer(String contactFlowId, String sourcePhoneNumber, String destinationPhoneNumber) {
        connectContactService.startOutboundVoiceContact(contactFlowId, sourcePhoneNumber, destinationPhoneNumber);
    }
}
```

## Actuator Health

If `spring-boot-actuator` is on the classpath, the starter contributes an `amazonConnectHealthIndicator`. It validates reachability by calling `DescribeInstance` when `amazon.connect.instance-id` is configured.

## Real Integration Testing

Amazon Connect does not have LocalStack support. Real-instance integration tests should be opt-in and gated by environment variables such as `AWS_REGION` and `AMAZON_CONNECT_INSTANCE_ID`.

## Publishing Notes

The POM is prepared for Maven Central metadata, source jars, javadoc jars, and a `central-release` profile for GPG signing. Before publishing, verify the `io.github.karthik-dev` namespace in the Sonatype Central Publishing Portal and configure signing credentials locally or in CI.

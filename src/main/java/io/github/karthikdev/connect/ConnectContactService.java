package io.github.karthikdev.connect;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.util.Assert;

import software.amazon.awssdk.services.connect.ConnectClient;
import software.amazon.awssdk.services.connect.model.Channel;
import software.amazon.awssdk.services.connect.model.CurrentMetric;
import software.amazon.awssdk.services.connect.model.CurrentMetricResult;
import software.amazon.awssdk.services.connect.model.FilterV2;
import software.amazon.awssdk.services.connect.model.GetCurrentMetricDataResponse;
import software.amazon.awssdk.services.connect.model.GetMetricDataV2Response;
import software.amazon.awssdk.services.connect.model.GetCurrentMetricDataRequest;
import software.amazon.awssdk.services.connect.model.GetMetricDataV2Request;
import software.amazon.awssdk.services.connect.model.ListQueuesRequest;
import software.amazon.awssdk.services.connect.model.ListRoutingProfilesRequest;
import software.amazon.awssdk.services.connect.model.MetricResultV2;
import software.amazon.awssdk.services.connect.model.MetricV2;
import software.amazon.awssdk.services.connect.model.QueueSummary;
import software.amazon.awssdk.services.connect.model.ResourceNotFoundException;
import software.amazon.awssdk.services.connect.model.RoutingProfileSummary;
import software.amazon.awssdk.services.connect.model.StartOutboundVoiceContactRequest;
import software.amazon.awssdk.services.connect.model.StartOutboundVoiceContactResponse;

/**
 * Thin convenience layer for common Amazon Connect contact-center operations.
 */
public class ConnectContactService {

    private final ConnectClient connectClient;

    private final AmazonConnectProperties properties;

    public ConnectContactService(ConnectClient connectClient, AmazonConnectProperties properties) {
        this.connectClient = connectClient;
        this.properties = properties;
    }

    public StartOutboundVoiceContactResponse startOutboundVoiceContact(
            String contactFlowId,
            String sourcePhoneNumber,
            String destinationPhoneNumber
    ) {
        return startOutboundVoiceContact(properties.getInstanceId(), contactFlowId, sourcePhoneNumber, destinationPhoneNumber);
    }

    public StartOutboundVoiceContactResponse startOutboundVoiceContact(
            String instanceId,
            String contactFlowId,
            String sourcePhoneNumber,
            String destinationPhoneNumber
    ) {
        assertText(instanceId, "instanceId");
        assertText(contactFlowId, "contactFlowId");
        assertText(sourcePhoneNumber, "sourcePhoneNumber");
        assertText(destinationPhoneNumber, "destinationPhoneNumber");

        return connectClient.startOutboundVoiceContact(StartOutboundVoiceContactRequest.builder()
                .instanceId(instanceId)
                .contactFlowId(contactFlowId)
                .sourcePhoneNumber(sourcePhoneNumber)
                .destinationPhoneNumber(destinationPhoneNumber)
                .build());
    }

    public List<CurrentMetricResult> getCurrentMetricData(String queueId, List<CurrentMetric> metrics) {
        assertText(queueId, "queueId");
        Assert.notEmpty(metrics, "metrics must not be empty");

        GetCurrentMetricDataResponse response = connectClient.getCurrentMetricData(GetCurrentMetricDataRequest.builder()
                .instanceId(requiredConfiguredInstanceId())
                .filters(filter -> filter.queues(queueId).channels(Channel.VOICE))
                .currentMetrics(metrics)
                .build());
        return response.metricResults();
    }

    public List<MetricResultV2> getMetricDataV2(
            String queueId,
            Instant startTime,
            Instant endTime,
            List<MetricV2> metrics
    ) {
        assertText(queueId, "queueId");
        Assert.notNull(startTime, "startTime must not be null");
        Assert.notNull(endTime, "endTime must not be null");
        Assert.notEmpty(metrics, "metrics must not be empty");
        Assert.isTrue(endTime.isAfter(startTime), "endTime must be after startTime");

        GetMetricDataV2Response response = connectClient.getMetricDataV2(GetMetricDataV2Request.builder()
                .resourceArn(requiredConfiguredInstanceArn())
                .startTime(startTime)
                .endTime(endTime)
                .filters(List.of(
                        FilterV2.builder().filterKey("QUEUE").filterValues(queueId).build(),
                        FilterV2.builder().filterKey("CHANNEL").filterValues(Channel.VOICE.toString()).build()))
                .metrics(metrics)
                .build());
        return response.metricResults();
    }

    public Optional<QueueSummary> findQueueByName(String queueName) {
        assertText(queueName, "queueName");

        return connectClient.listQueuesPaginator(ListQueuesRequest.builder()
                        .instanceId(requiredConfiguredInstanceId())
                        .build())
                .queueSummaryList()
                .stream()
                .filter(queue -> queueName.equals(queue.name()))
                .findFirst();
    }

    public Optional<RoutingProfileSummary> findRoutingProfileByName(String routingProfileName) {
        assertText(routingProfileName, "routingProfileName");

        return connectClient.listRoutingProfilesPaginator(ListRoutingProfilesRequest.builder()
                        .instanceId(requiredConfiguredInstanceId())
                        .build())
                .routingProfileSummaryList()
                .stream()
                .filter(profile -> routingProfileName.equals(profile.name()))
                .findFirst();
    }

    public QueueSummary getQueueByName(String queueName) {
        return findQueueByName(queueName)
                .orElseThrow(() -> ResourceNotFoundException.builder()
                        .message("Queue not found: " + queueName)
                        .build());
    }

    public RoutingProfileSummary getRoutingProfileByName(String routingProfileName) {
        return findRoutingProfileByName(routingProfileName)
                .orElseThrow(() -> ResourceNotFoundException.builder()
                        .message("Routing profile not found: " + routingProfileName)
                        .build());
    }

    private String requiredConfiguredInstanceId() {
        String instanceId = properties.getInstanceId();
        assertText(instanceId, "amazon.connect.instance-id");
        return instanceId;
    }

    private String requiredConfiguredInstanceArn() {
        String instanceArn = properties.getInstanceArn();
        assertText(instanceArn, "amazon.connect.instance-arn");
        return instanceArn;
    }

    private void assertText(String value, String name) {
        Assert.hasText(value, name + " must not be blank");
    }
}

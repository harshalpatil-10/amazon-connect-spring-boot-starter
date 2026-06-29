package io.github.karthikdev.connect;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import software.amazon.awssdk.services.connect.ConnectClient;
import software.amazon.awssdk.services.connect.model.CurrentMetric;
import software.amazon.awssdk.services.connect.model.CurrentMetricName;
import software.amazon.awssdk.services.connect.model.CurrentMetricResult;
import software.amazon.awssdk.services.connect.model.GetCurrentMetricDataRequest;
import software.amazon.awssdk.services.connect.model.GetCurrentMetricDataResponse;
import software.amazon.awssdk.services.connect.model.GetMetricDataV2Response;
import software.amazon.awssdk.services.connect.model.GetMetricDataV2Request;
import software.amazon.awssdk.services.connect.model.ListQueuesRequest;
import software.amazon.awssdk.services.connect.model.ListQueuesResponse;
import software.amazon.awssdk.services.connect.model.ListRoutingProfilesRequest;
import software.amazon.awssdk.services.connect.model.ListRoutingProfilesResponse;
import software.amazon.awssdk.services.connect.model.MetricResultV2;
import software.amazon.awssdk.services.connect.model.MetricV2;
import software.amazon.awssdk.services.connect.model.QueueSummary;
import software.amazon.awssdk.services.connect.model.RoutingProfileSummary;
import software.amazon.awssdk.services.connect.model.StartOutboundVoiceContactRequest;
import software.amazon.awssdk.services.connect.model.StartOutboundVoiceContactResponse;
import software.amazon.awssdk.services.connect.paginators.ListQueuesIterable;
import software.amazon.awssdk.services.connect.paginators.ListRoutingProfilesIterable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConnectContactServiceTest {

    private final ConnectClient connectClient = mock(ConnectClient.class);

    private final AmazonConnectProperties properties = new AmazonConnectProperties();

    private ConnectContactService service;

    @BeforeEach
    void setUp() {
        properties.setInstanceId("instance-1");
        properties.setRegion("us-east-1");
        properties.setInstanceArn("arn:aws:connect:us-east-1:123456789012:instance/instance-1");
        service = new ConnectContactService(connectClient, properties);
    }

    @Test
    void startsOutboundVoiceContact() {
        StartOutboundVoiceContactResponse response = StartOutboundVoiceContactResponse.builder()
                .contactId("contact-1")
                .build();
        when(connectClient.startOutboundVoiceContact(any(StartOutboundVoiceContactRequest.class))).thenReturn(response);

        assertThat(service.startOutboundVoiceContact("flow-1", "+15555550100", "+15555550101").contactId())
                .isEqualTo("contact-1");
        verify(connectClient).startOutboundVoiceContact(any(StartOutboundVoiceContactRequest.class));
    }

    @Test
    void getsCurrentMetricData() {
        CurrentMetricResult metricData = CurrentMetricResult.builder().build();
        when(connectClient.getCurrentMetricData(any(GetCurrentMetricDataRequest.class))).thenReturn(
                GetCurrentMetricDataResponse.builder().metricResults(metricData).build());

        List<CurrentMetricResult> result = service.getCurrentMetricData("queue-1", List.of(CurrentMetric.builder()
                .name(CurrentMetricName.AGENTS_ONLINE)
                .build()));

        assertThat(result).containsExactly(metricData);
    }

    @Test
    void getsMetricDataV2() {
        MetricResultV2 metricData = MetricResultV2.builder().build();
        when(connectClient.getMetricDataV2(any(GetMetricDataV2Request.class))).thenReturn(
                GetMetricDataV2Response.builder().metricResults(metricData).build());

        List<MetricResultV2> result = service.getMetricDataV2(
                "queue-1",
                Instant.parse("2024-01-01T00:00:00Z"),
                Instant.parse("2024-01-01T01:00:00Z"),
                List.of(MetricV2.builder().name("CONTACTS_HANDLED").build()));

        assertThat(result).containsExactly(metricData);
    }

    @Test
    void findsQueueByName() {
        QueueSummary queue = QueueSummary.builder().id("queue-1").name("Support").build();
        ListQueuesIterable iterable = new ListQueuesIterable(connectClient, ListQueuesRequest.builder()
                .instanceId("instance-1")
                .build());
        when(connectClient.listQueues(any(ListQueuesRequest.class))).thenReturn(ListQueuesResponse.builder()
                .queueSummaryList(queue)
                .build());
        when(connectClient.listQueuesPaginator(any(ListQueuesRequest.class))).thenReturn(iterable);

        Optional<QueueSummary> result = service.findQueueByName("Support");

        assertThat(result).contains(queue);
    }

    @Test
    void findsRoutingProfileByName() {
        RoutingProfileSummary profile = RoutingProfileSummary.builder().id("profile-1").name("Default").build();
        ListRoutingProfilesIterable iterable = new ListRoutingProfilesIterable(connectClient, ListRoutingProfilesRequest.builder()
                .instanceId("instance-1")
                .build());
        when(connectClient.listRoutingProfiles(any(ListRoutingProfilesRequest.class))).thenReturn(ListRoutingProfilesResponse.builder()
                .routingProfileSummaryList(profile)
                .build());
        when(connectClient.listRoutingProfilesPaginator(any(ListRoutingProfilesRequest.class))).thenReturn(iterable);

        Optional<RoutingProfileSummary> result = service.findRoutingProfileByName("Default");

        assertThat(result).contains(profile);
    }
}

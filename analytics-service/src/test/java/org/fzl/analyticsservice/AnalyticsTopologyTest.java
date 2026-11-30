package org.fzl.analyticsservice;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.test.TestRecord;
import org.fzl.analyticsservice.store.AnalyticsStore;
import org.fzl.analyticsservice.streams.AnalyticsTopology;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsTopologyTest {
    private TopologyTestDriver testDriver;
    private TestInputTopic<String, ObjectNode> inputTopic;
    private AnalyticsStore store;
    private ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        store = new AnalyticsStore();
        AnalyticsTopology topology = new AnalyticsTopology();
        // Inject the mock store via reflection (since we don't use Spring in this test)
        try {
            var field = AnalyticsTopology.class.getDeclaredField("store");
            field.setAccessible(true);
            field.set(topology, store);
        } catch (Exception e) { fail(e); }

        StreamsBuilder builder = new StreamsBuilder();
        topology.orderAnalytics(builder, mapper);
        testDriver = new TopologyTestDriver(builder.build());

        JsonSerde<ObjectNode> jsonSerde = new JsonSerde<>(ObjectNode.class, mapper);
        inputTopic = testDriver.createInputTopic("order-events", Serdes.String().serializer(), jsonSerde.serializer());
    }

    @Test
    void aggregatesOrdersIn5SecondWindow() {
        Instant now = Instant.now();

        ObjectNode order1 = mapper.createObjectNode().put("totalAmount", 100.50);
        ObjectNode order2 = mapper.createObjectNode().put("totalAmount", 50.25);

        inputTopic.pipeInput(new TestRecord<>("o1", order1, now));
        inputTopic.pipeInput(new TestRecord<>("o2", order2, now.plusMillis(1000)));

        // Advance time to trigger window close
        testDriver.advanceWallClockTime(Duration.ofSeconds(10));

        var latest = store.latest();
        assertNotNull(latest);
        assertEquals(2, latest.orderCount());
        assertEquals(150.75, latest.totalAmount().doubleValue());
    }
}
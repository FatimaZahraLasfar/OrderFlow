package org.fzl.analyticsservice.streams;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.fzl.analyticsservice.dto.AnalyticsResult;
import org.fzl.analyticsservice.store.AnalyticsStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

@Configuration
public class AnalyticsTopology {

    @Autowired
    private AnalyticsStore store;

    @Bean
    public KStream<String, JsonNode> orderAnalytics(StreamsBuilder builder, ObjectMapper mapper) {
        // We receive JSON strings from the order-service
        JsonSerde<JsonNode> jsonSerde = new JsonSerde<>(JsonNode.class, mapper);

        KStream<String, JsonNode> orders = builder
                .stream("order-events", Consumed.with(Serdes.String(), jsonSerde));

        // Only process OrderCreatedEvent (it contains the totalAmount)
        KStream<String, JsonNode> createdOrders = orders.filter((k, v) ->
                v != null && v.has("totalAmount"));

        // Group all orders under a single key "all-orders"
        KGroupedStream<String, JsonNode> grouped = createdOrders
                .groupBy((k, v) -> "all-orders", Grouped.with(Serdes.String(), jsonSerde));

        // Apply a 5-second Tumbling Window
        TimeWindowedKStream<String, JsonNode> windowed = grouped
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)));

        // Aggregate: return a JSON string "{count: X, total: Y}"
        KTable<Windowed<String>, String> aggregated = windowed.aggregate(
                () -> "{\"count\":0,\"total\":0}",
                (k, v, agg) -> {
                    long count = 0; BigDecimal total = BigDecimal.ZERO;
                    try {
                        JsonNode a = mapper.readTree(agg);
                        count = a.get("count").asLong();
                        total = a.get("total").decimalValue();
                    } catch (Exception ignored) {}

                    count++;
                    total = total.add(v.get("totalAmount").decimalValue());
                    return "{\"count\":" + count + ",\"total\":" + total + "}";
                },
                Materialized.with(Serdes.String(), Serdes.String())
        );

        // Push the result to the Spring In-Memory Store
        aggregated.toStream().foreach((windowKey, value) -> {
            Instant start = Instant.ofEpochMilli(windowKey.window().start());
            Instant end = Instant.ofEpochMilli(windowKey.window().end());
            try {
                JsonNode agg = mapper.readTree(value);
                store.put(new AnalyticsResult(
                        start, end, agg.get("count").asLong(), agg.get("total").decimalValue()));
            } catch (Exception ignored) {}
        });

        return orders;
    }
}
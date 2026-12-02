package org.pipelineframework.tpfgo.common.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public final class PaymentOutcomeJsonDeserializer extends ValueDeserializer<PaymentOutcome> {

    @Override
    public PaymentOutcome deserialize(JsonParser parser, DeserializationContext context) {
        JsonNode node = context.readTree(parser);
        String type = resolveType(node);
        if ("captured".equals(type)) {
            JsonNode captured = node.has("captured") ? node.get("captured") : node;
            return new PaymentCaptured(
                uuid(captured, "orderId"),
                uuid(captured, "paymentId"),
                instant(captured, "processedAt"),
                decimal(captured, "amount"),
                text(captured, "currency"));
        }
        if ("rejected".equals(type)) {
            JsonNode rejected = node.has("rejected") ? node.get("rejected") : node;
            return new PaymentRejected(
                uuid(rejected, "orderId"),
                instant(rejected, "processedAt"),
                decimal(rejected, "amount"),
                text(rejected, "currency"),
                text(rejected, "failureCode"),
                text(rejected, "failureReason"));
        }
        if ("requiresReview".equals(type)) {
            JsonNode review = node.has("requiresReview") ? node.get("requiresReview") : node;
            return new PaymentRequiresReview(
                uuid(review, "orderId"),
                instant(review, "processedAt"),
                decimal(review, "amount"),
                text(review, "currency"),
                text(review, "reviewReason"));
        }
        return context.reportInputMismatch(PaymentOutcome.class, "Unsupported PaymentOutcome type: %s", type);
    }

    private String resolveType(JsonNode node) {
        String type = node.path("type").asString("");
        if (!type.isBlank()) {
            return type;
        }
        if (node.hasNonNull("captured")) {
            return "captured";
        }
        if (node.hasNonNull("rejected")) {
            return "rejected";
        }
        if (node.hasNonNull("requiresReview")) {
            return "requiresReview";
        }
        return "";
    }


    private UUID uuid(JsonNode node, String fieldName) {
        return UUID.fromString(text(node, fieldName));
    }

    private Instant instant(JsonNode node, String fieldName) {
        return Instant.parse(text(node, fieldName));
    }

    private BigDecimal decimal(JsonNode node, String fieldName) {
        return new BigDecimal(text(node, fieldName));
    }

    private String text(JsonNode node, String fieldName) {
        return node.path(fieldName).asString("");
    }
}

package org.pipelineframework.tpfgo.common.domain;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public final class PaymentOutcomeJsonSerializer extends ValueSerializer<PaymentOutcome> {

    @Override
    public void serialize(PaymentOutcome value, JsonGenerator generator, SerializationContext serializers) {
        generator.writeStartObject();
        if (value instanceof PaymentCaptured captured) {
            generator.writeStringProperty("type", "captured");
            generator.writeStringProperty("orderId", captured.orderId().toString());
            generator.writeStringProperty("paymentId", captured.paymentId().toString());
            generator.writeStringProperty("processedAt", captured.processedAt().toString());
            generator.writeStringProperty("amount", captured.amount().toPlainString());
            generator.writeStringProperty("currency", captured.currency());
        } else if (value instanceof PaymentRejected rejected) {
            generator.writeStringProperty("type", "rejected");
            generator.writeStringProperty("orderId", rejected.orderId().toString());
            generator.writeStringProperty("processedAt", rejected.processedAt().toString());
            generator.writeStringProperty("amount", rejected.amount().toPlainString());
            generator.writeStringProperty("currency", rejected.currency());
            generator.writeStringProperty("failureCode", rejected.failureCode());
            generator.writeStringProperty("failureReason", rejected.failureReason());
        } else if (value instanceof PaymentRequiresReview review) {
            generator.writeStringProperty("type", "requiresReview");
            generator.writeStringProperty("orderId", review.orderId().toString());
            generator.writeStringProperty("processedAt", review.processedAt().toString());
            generator.writeStringProperty("amount", review.amount().toPlainString());
            generator.writeStringProperty("currency", review.currency());
            generator.writeStringProperty("reviewReason", review.reviewReason());
        } else {
            serializers.reportMappingProblem("Unsupported PaymentOutcome type: %s", value.getClass().getName());
            return;
        }
        generator.writeEndObject();
    }
}

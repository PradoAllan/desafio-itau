package com.aprado.transacaoApi.config.metrics;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

@Component
public class ResponseStatusMetrics {

    private final MeterRegistry registry;

    public ResponseStatusMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    public void registerValidationViolation(String field, String rule) {
        Counter.builder("transacao.validation.violations")
                .description("Validation rules violated by rejected transacoes, by field and rule.")
                .tag("field", field)
                .tag("rule", rule)
                .register(registry)
                .increment();
    }
}
package com.aprado.transacaoApi.config.metrics;

import org.springframework.stereotype.Component;

import com.aprado.transacaoApi.repository.TransacaoRepository;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;

@Component
public class TransacaoMetrics {
    
    public TransacaoMetrics(MeterRegistry registry, TransacaoRepository transacaoRepository) {
        Gauge.builder("transacao.in.memory", transacaoRepository, repository -> repository.getTransacaoCount())
                                    .description("Shows the number of transacoes in memory.")
                                    .register(registry);
    }
}

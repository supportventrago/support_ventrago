package ru.egartech.balancepredictionservice.config;

import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.contrib.sampler.RuleBasedRoutingSampler;
import io.opentelemetry.exporter.prometheus.PrometheusHttpServer;
import io.opentelemetry.sdk.autoconfigure.spi.AutoConfigurationCustomizerProvider;
import io.opentelemetry.sdk.autoconfigure.spi.ConfigProperties;
import io.opentelemetry.sdk.metrics.export.MetricReader;
import io.opentelemetry.sdk.trace.samplers.Sampler;
import io.opentelemetry.semconv.UrlAttributes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class OpenTelemetryConfig {

    @Value("${metric.port}")
    private int metricPort;

    @Bean
    public AutoConfigurationCustomizerProvider otelCustomizer() {
        return autoConfigurationCustomizer -> {
            autoConfigurationCustomizer.addMetricReaderCustomizer((MetricReader metricReader, ConfigProperties configProperties) ->
                    PrometheusHttpServer
                            .builder()
                            .setPort(metricPort)
                            .build());
            autoConfigurationCustomizer.addSamplerCustomizer((Sampler sampler, ConfigProperties configProperties) ->
                    RuleBasedRoutingSampler
                            .builder(SpanKind.SERVER, sampler)
                            .drop(UrlAttributes.URL_PATH, "^/actuator")
                            .build());
        };
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}

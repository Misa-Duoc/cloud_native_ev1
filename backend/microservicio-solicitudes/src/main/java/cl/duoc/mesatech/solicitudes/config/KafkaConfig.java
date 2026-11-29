// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.KafkaUtils;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.databind.json.JsonMapper;

@Configuration(proxyBeanMethods = false)
public class KafkaConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaConfig.class);

    @Bean
    public RecordMessageConverter kafkaMessageConverter(JsonMapper jsonMapper) {
        return new StringJacksonJsonMessageConverter(jsonMapper);
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler((registro, excepcion) -> {
            var causa = NestedExceptionUtils.getMostSpecificCause(excepcion);
            log.error(
                    "grupo={} topico={} particion={} offset={} resultado=FALLO_DE_PROCESAMIENTO causa={}",
                    KafkaUtils.getConsumerGroupId(), registro.topic(),
                    registro.partition(), registro.offset(), causa.getClass().getSimpleName());
        }, new FixedBackOff(1000L, 2L));
    }
}
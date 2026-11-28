package cl.duoc.mesatech.catalogo.publisher;

import cl.duoc.mesatech.catalogo.dto.CategoriaCreadaEvento;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class CategoriaPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public CategoriaPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.exchange}") String exchange,
            @Value("${app.rabbitmq.routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publicar(CategoriaCreadaEvento evento) {
        String eventId = evento.eventId().toString();
        CorrelationData correlacion = new CorrelationData(eventId);

        rabbitTemplate.convertAndSend(exchange, routingKey, evento, mensaje -> {
            mensaje.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            mensaje.getMessageProperties().setMessageId(eventId);
            return mensaje;
        }, correlacion);

        try {
            CorrelationData.Confirm confirmacion =
                    correlacion.getFuture().get(10, TimeUnit.SECONDS);

            if (!confirmacion.ack()) {
                throw new AmqpException("RabbitMQ rechazó el evento " + eventId);
            }
            if (correlacion.getReturned() != null) {
                throw new AmqpException("El evento " + eventId + " no llegó a una cola");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AmqpException("Se interrumpió la confirmación del evento " + eventId, e);
        } catch (ExecutionException | TimeoutException e) {
            throw new AmqpException("No se pudo confirmar el evento " + eventId, e);
        }
    }
}
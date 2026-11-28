package cl.duoc.mesatech.solicitudes.listener;

import cl.duoc.mesatech.solicitudes.dto.CategoriaCreadaEvento;
import cl.duoc.mesatech.solicitudes.model.CategoriaLocal;
import cl.duoc.mesatech.solicitudes.repository.CategoriaLocalRepositorio;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CategoriaCreadaListener {

    private static final Logger log = LoggerFactory.getLogger(CategoriaCreadaListener.class);

    private final CategoriaLocalRepositorio repositorio;
    private final Validator validator;

    public CategoriaCreadaListener(CategoriaLocalRepositorio repositorio, Validator validator) {
        this.repositorio = repositorio;
        this.validator = validator;
    }

    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void recibir(CategoriaCreadaEvento evento) {
        var violaciones = validator.validate(evento);
        if (!violaciones.isEmpty()) {
            String motivo = violaciones.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining(", "));
            log.warn("Categoría rechazada eventId={} motivo={}", evento.eventId(), motivo);
            throw new AmqpRejectAndDontRequeueException("Evento de categoría inválido");
        }

        repositorio.save(new CategoriaLocal(
                evento.categoriaId(),
                evento.nombre(),
                evento.eventId().toString(),
                evento.fechaEvento()
        ));

        log.info("Categoría local guardada eventId={} categoriaId={}",
                evento.eventId(), evento.categoriaId());
    }
}
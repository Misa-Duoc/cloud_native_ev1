package cl.duoc.mesatech.catalogo.service;

import cl.duoc.mesatech.catalogo.dto.CrearCategoriaPeticion;
import cl.duoc.mesatech.catalogo.model.Categoria;
import cl.duoc.mesatech.catalogo.repository.CategoriaRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import cl.duoc.mesatech.catalogo.dto.CategoriaCreadaEvento;
import cl.duoc.mesatech.catalogo.publisher.CategoriaPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;

import java.time.Instant;
import java.util.UUID;

@Service
public class CatalogoServicio {

    private static final Logger log = LoggerFactory.getLogger(CatalogoServicio.class);

    private final CategoriaRepositorio categoriaRepositorio;
    private final CategoriaPublisher categoriaPublisher;

    public CatalogoServicio(
            CategoriaRepositorio categoriaRepositorio,
            CategoriaPublisher categoriaPublisher) {
        this.categoriaRepositorio = categoriaRepositorio;
        this.categoriaPublisher = categoriaPublisher;
    }

    public Categoria crearCategoria(CrearCategoriaPeticion peticion) {
        Categoria categoria = new Categoria();
        categoria.setNombre(peticion.getNombre());
        categoria.setDescripcion(peticion.getDescripcion());

        Categoria guardada = categoriaRepositorio.save(categoria);
        CategoriaCreadaEvento evento = new CategoriaCreadaEvento(
                UUID.randomUUID(),
                "categoria.creada",
                Instant.now(),
                guardada.getId(),
                guardada.getNombre()
        );

        try {
            categoriaPublisher.publicar(evento);
            log.info("Publicación confirmada eventId={} categoriaId={}",
                    evento.eventId(), evento.categoriaId());
        } catch (AmqpException e) {
            log.warn("Categoría guardada, publicación sin confirmar eventId={} categoriaId={}",
                    evento.eventId(), evento.categoriaId());
            throw e;
        }

        return guardada;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepositorio.findAll();
    }

    public Optional<Categoria> buscarCategoria(Long id) {
        return categoriaRepositorio.findById(id);
    }
    
    public Categoria actualizarCategoria(Long id, CrearCategoriaPeticion peticion) {
       
        Categoria categoriaExistente = categoriaRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con el ID: " + id));

       
        categoriaExistente.setNombre(peticion.getNombre());
        categoriaExistente.setDescripcion(peticion.getDescripcion());

        return categoriaRepositorio.save(categoriaExistente);
    }

    //Se clasifica como void ya que su retorno no debe entregar nigun valor 
    public void eliminarCategoria(Long id) {
        
        if (!categoriaRepositorio.existsById(id)) {
            throw new RuntimeException("Categoría no encontrada con el ID: " + id);
        }
        categoriaRepositorio.deleteById(id);
    }
}
package com.c.c.sistema_bodega.service.impl;

import com.c.c.sistema_bodega.model.Producto;
import com.c.c.sistema_bodega.repository.ProductoRepository;
import com.c.c.sistema_bodega.service.IMonitoringService;
import com.c.c.sistema_bodega.service.IProductoService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.service.spi.InjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductoServiceImpl implements IProductoService {

    private final ProductoRepository productoRepository;
    private final IMonitoringService monitoringService;

    @Override
    @Transactional
    @CircuitBreaker(name = "productoService", fallbackMethod = "fallbackGuardarProducto")
    @Retry(name = "productoService")
    public Producto guardarProducto(Producto producto) {
        log.info("Guardando nuevo producto: {}", producto.getNombre());
        
        // La validación de precio negativo ahora se maneja por anotaciones en la entidad
        // Pero podemos añadir lógica de negocio adicional aquí si fuera necesario.
        
        Producto guardado = productoRepository.save(producto);
        monitoringService.logCustomParameter("producto_guardado_id", guardado.getId());
        return guardado;
    }

    @Override
    @Transactional(readOnly = true)
    @CircuitBreaker(name = "productoService", fallbackMethod = "fallbackObtenerProductos")
    public List<Producto> obtenerProductos() {
        return productoRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> obtenerProductoPorId(Long id) {
        return productoRepository.findById(id);
    }

    @Override
    @Transactional
    @CircuitBreaker(name = "productoService")
    public Producto actualizarProducto(Long id, Producto productoDetalles) {
        return productoRepository.findById(id)
                .map(producto -> {
                    producto.setNombre(productoDetalles.getNombre());
                    producto.setDescripcion(productoDetalles.getDescripcion());
                    producto.setPrecio(productoDetalles.getPrecio());
                    producto.setStock(productoDetalles.getStock());
                    return productoRepository.save(producto);
                })
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
    }

    @Override
    @Transactional
    @CircuitBreaker(name = "productoService")
    public Optional<Producto> eliminarProducto(Long id) {
        return productoRepository.findById(id)
                .map(producto -> {
                    productoRepository.delete(producto);
                    return Optional.of(producto);
                })
                .orElse(Optional.empty());
    }

    // Métodos de Fallback para Resiliencia
    public Producto fallbackGuardarProducto(Producto producto, Throwable t) {
        log.error("Fallo al guardar producto. Entrando en fallback. Error: {}", t.getMessage());
        monitoringService.recordException(t);
        // Aquí podrías devolver un objeto "vacío", lanzar una excepción personalizada 
        // o realizar una acción de contingencia.
        throw new RuntimeException("El servicio de base de datos no está disponible temporalmente.");
    }

    public List<Producto> fallbackObtenerProductos(Throwable t) {
        log.error("Fallo al obtener productos. Entrando en fallback. Error: {}", t.getMessage());
        return List.of(); // Devolvemos lista vacía como degradación elegante
    }
}

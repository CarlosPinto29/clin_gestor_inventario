package com.c.c.sistema_bodega.service.impl;

import com.c.c.sistema_bodega.model.Producto;
import com.c.c.sistema_bodega.repository.ProductoRepository;
import com.c.c.sistema_bodega.service.IMonitoringService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private IMonitoringService monitoringService;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = Producto.builder()
                .id(1L)
                .nombre("Producto de Prueba")
                .descripcion("Descripción de prueba")
                .precio(10.50)
                .stock(100)
                .build();
    }

    @Test
    @DisplayName("Debería guardar un producto exitosamente y registrar en el monitoreo")
    void guardarProducto_DeberiaGuardarCorrectamente() {
        // Given
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        // When
        Producto guardado = productoService.guardarProducto(producto);

        // Then
        assertNotNull(guardado);
        assertEquals(producto.getNombre(), guardado.getNombre());
        verify(productoRepository).save(producto);
        verify(monitoringService).logCustomParameter(eq("producto_guardado_id"), eq(1L));
    }

    @Test
    @DisplayName("Debería obtener todos los productos")
    void obtenerProductos_DeberiaRetornarLista() {
        // Given
        when(productoRepository.findAll()).thenReturn(List.of(producto));

        // When
        List<Producto> productos = productoService.obtenerProductos();

        // Then
        assertFalse(productos.isEmpty());
        assertEquals(1, productos.size());
        verify(productoRepository).findAll();
    }

    @Test
    @DisplayName("Debería obtener un producto por ID")
    void obtenerProductoPorId_DeberiaRetornarProducto() {
        // Given
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // When
        Optional<Producto> encontrado = productoService.obtenerProductoPorId(1L);

        // Then
        assertTrue(encontrado.isPresent());
        assertEquals(1L, encontrado.get().getId());
        verify(productoRepository).findById(1L);
    }

    @Test
    @DisplayName("Debería actualizar un producto existente")
    void actualizarProducto_DeberiaActualizarYGuardar() {
        // Given
        Producto detallesNuevos = Producto.builder()
                .nombre("Nombre Actualizado")
                .descripcion("Nueva Descrip")
                .precio(20.0)
                .stock(50)
                .build();

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        // When
        Producto actualizado = productoService.actualizarProducto(1L, detallesNuevos);

        // Then
        assertNotNull(actualizado);
        assertEquals("Nombre Actualizado", producto.getNombre()); // El mock modifica el objeto original en este caso
        verify(productoRepository).save(producto);
    }

    @Test
    @DisplayName("Debería lanzar excepción al intentar actualizar un producto inexistente")
    void actualizarProducto_DeberiaLanzarExcepcionSiNoExiste() {
        // Given
        when(productoRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> 
            productoService.actualizarProducto(1L, producto)
        );
    }

    @Test
    @DisplayName("Debería eliminar un producto si existe")
    void eliminarProducto_DeberiaEliminarYRetornarOptional() {
        // Given
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // When
        Optional<Producto> eliminado = productoService.eliminarProducto(1L);

        // Then
        assertTrue(eliminado.isPresent());
        verify(productoRepository).delete(producto);
    }

    @Test
    @DisplayName("Debería retornar Optional vacío si el producto a eliminar no existe")
    void eliminarProducto_DeberiaRetornarVacioSiNoExiste() {
        // Given
        when(productoRepository.findById(1L)).thenReturn(Optional.empty());

        // When
        Optional<Producto> eliminado = productoService.eliminarProducto(1L);

        // Then
        assertFalse(eliminado.isPresent());
        verify(productoRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Fallback de guardado debería registrar la excepción y lanzar RuntimeException")
    void fallbackGuardarProducto_DeberiaRegistrarErrorYLanzarExcepcion() {
        // Given
        Throwable error = new RuntimeException("Error simulado");

        // When & Then
        assertThrows(RuntimeException.class, () -> 
            productoService.fallbackGuardarProducto(producto, error)
        );
        verify(monitoringService).recordException(error);
    }

    @Test
    @DisplayName("Fallback de obtener productos debería retornar una lista vacía")
    void fallbackObtenerProductos_DeberiaRetornarListaVacia() {
        // Given
        Throwable error = new RuntimeException("Error simulado");

        // When
        List<Producto> resultado = productoService.fallbackObtenerProductos(error);

        // Then
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }
}

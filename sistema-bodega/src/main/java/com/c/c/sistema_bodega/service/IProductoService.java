package com.c.c.sistema_bodega.service;

import com.c.c.sistema_bodega.model.Producto;
import java.util.List;
import java.util.Optional;

public interface IProductoService {
    Producto guardarProducto(Producto producto);
    List<Producto> obtenerProductos();
    Optional<Producto> obtenerProductoPorId(Long id);
    Producto actualizarProducto(Long id, Producto producto);
    Optional<Producto> eliminarProducto(Long id);
}

package com.c.c.sistema_bodega.service;


import com.c.c.sistema_bodega.model.Producto;
import com.c.c.sistema_bodega.repository.ProductoRepository;
import com.newrelic.api.agent.NewRelic;
import com.newrelic.api.agent.Trace;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    //inyectamos la variable del repositorio
    @Autowired
    private ProductoRepository productoRepository;

    @Trace(dispatcher = true)
    public Producto guardarProducto(Producto productoNuevo) {
        if ( productoNuevo.getPrecio() < 0){
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }

        NewRelic.addCustomParameter("productosStatus", productoNuevo.getId());
        return productoRepository.save(productoNuevo);
    }

    public List<Producto> obtenerProductos() {
        return productoRepository.findAll();
    }

    public Producto productoId(Long id) {

        return productoRepository.findById(id).orElse(null);
    }

    public Producto actualizarProducto(Long id, Producto actualizarProductoId) {
        Producto existeProducto = productoRepository.findById(id).orElse(null);

        if (existeProducto != null) {
            existeProducto.setNombre(actualizarProductoId.getNombre());
            existeProducto.setDescripcion(actualizarProductoId.getDescripcion());
            existeProducto.setPrecio(actualizarProductoId.getPrecio());
            existeProducto.setStock(actualizarProductoId.getStock());

            existeProducto = productoRepository.save(existeProducto);
        }

        return existeProducto;

    }

    public Producto eliminarProducto(Long id) {

        Producto productosEliminar = productoRepository.findById(id).orElse(null);

        if(productosEliminar != null) {
            productoRepository.delete(productosEliminar);
        }

        return productosEliminar;

    }



}

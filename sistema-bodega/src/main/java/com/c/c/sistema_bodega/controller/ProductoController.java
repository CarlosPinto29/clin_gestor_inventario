package com.c.c.sistema_bodega.controller;

import com.c.c.sistema_bodega.model.Producto;
import com.c.c.sistema_bodega.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @PostMapping
    public ResponseEntity<Producto> crearProducto(@Valid @RequestBody Producto producto) {

        Producto nuevoProducto = productoService.guardarProducto(producto);
        return ResponseEntity.status(201).body(nuevoProducto);
    }

    @GetMapping
    public List<Producto> obtenerProductos() {
        return  productoService.obtenerProductos();
    }

    @GetMapping("/{id}")
    public Producto obtenerProductoId(@PathVariable Long id){
        return productoService.productoId(id);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Producto> actualizarProducto(@PathVariable Long id , @RequestBody Producto producto){

        Producto productoActualizado = productoService.actualizarProducto(id, producto);

        if(productoActualizado != null){
            return ResponseEntity.ok(productoActualizado);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Producto> eliminarProducto(@PathVariable Long id){
        Producto productoEliminado = productoService.eliminarProducto(id);

        if(productoEliminado != null){
            return ResponseEntity.ok(productoEliminado);
        } else {
            return ResponseEntity.notFound().build();
        }
    }


}

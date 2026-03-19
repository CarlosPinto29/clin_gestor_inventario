package com.c.c.sistema_bodega.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jdk.jfr.Description;
import lombok.*;
import org.antlr.v4.runtime.misc.NotNull;

@Table(name = "products")
@Entity
@AllArgsConstructor @NoArgsConstructor
@Getter @Setter
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @NotEmpty(message = "El Nombre no puede estar vacio")
    private String nombre;
    @NotNull
    private String descripcion;
    @NotNull
    @Min(value = 0, message = "El precio no puede ser negativo")
    private Double precio;
    @NotNull
    private Integer stock;

    public Double formatPrecio() {
        if (this.precio == null || this.precio <= 0) {
            this.precio = 0.0;
        }
        return this.precio;
    }

    public Integer formatStock() {
        if(this.stock == null || this.stock <= 0){
            this.stock = 0;
        }
        return stock;
    }


}

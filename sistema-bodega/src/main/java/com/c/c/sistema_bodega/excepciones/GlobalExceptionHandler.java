package com.c.c.sistema_bodega.excepciones;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

// 1. La antena parabólica: intercepta todos los errores de la aplicación
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 2. El filtro: Solo atrapa las excepciones de validación (@Valid)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> manejarErroresDeValidacion(MethodArgumentNotValidException ex) {

        // Creamos un diccionario vacío para guardar los errores limpios
        Map<String, String> errores = new HashMap<>();

        // 3. Extraemos el jugo: Recorremos la lista de errores feos de Java
        ex.getBindingResult().getAllErrors().forEach((error) -> {

            // Sacamos el nombre del campo que falló (ej: "precio")
            String campo = ((FieldError) error).getField();

            // Sacamos el mensaje que tú escribiste (ej: "El precio no puede ser negativo")
            String mensaje = error.getDefaultMessage();

            // Lo guardamos en el diccionario
            errores.put(campo, mensaje);
        });

        // 4. Devolvemos el diccionario. Spring lo convertirá en un JSON hermoso automáticamente.
        return errores;
    }
}
package com.upc.trashtracker.controladores;

import jakarta.persistence.EntityNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Rutas comunes de los CRUD. La forma oficial es listar / insertar / actualizar / eliminar / buscar-por-id.
 * Las variantes antiguas (listado, registrar, modificar, borrar, buscar-por-Id) se mantienen como alias
 * para no romper el frontend actual.
 */
final class Rutas {
    private Rutas() {}

    static final String LISTAR = "/listar";
    static final String LISTADO = "/listado";
    static final String INSERTAR = "/insertar";
    static final String REGISTRAR = "/registrar";
    static final String BUSCAR = "/buscar-por-id/{id}";
    static final String BUSCAR_ANTIGUO = "/buscar-por-Id/{id}";
    static final String ACTUALIZAR = "/actualizar/{id}";
    static final String MODIFICAR = "/modificar/{id}";
    static final String ELIMINAR = "/eliminar/{id}";
    static final String BORRAR = "/borrar/{id}";

    static <T> T o404(Optional<T> valor, String recurso, Long id) {
        return valor.orElseThrow(() -> new EntityNotFoundException(recurso + " no encontrado con ID: " + id));
    }

    static <E, R> List<R> mapear(List<E> lista, Function<E, R> f) {
        return lista.stream().map(f).toList();
    }
}

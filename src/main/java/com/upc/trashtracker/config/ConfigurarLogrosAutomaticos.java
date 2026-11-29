package com.upc.trashtracker.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConfigurarLogrosAutomaticos {
    private final JdbcTemplate jdbc;

    @EventListener(ApplicationReadyEvent.class)
    public void configurar() {
        configurar("primer reporte", "REPORTES_PUBLICADOS", 1);
        configurar("10 reportes", "REPORTES_PUBLICADOS", 10);
        configurar("asistente de evento", "ASISTENCIAS_VERIFICADAS", 1);
        jdbc.update("UPDATE logro SET tipo_criterio = 'REPORTES_RESUELTOS', cantidad_objetivo = 1, criterio = 'Tener un reporte validado como resuelto por la administración' WHERE lower(trim(nombre)) = 'reciclador novato' AND tipo_criterio IS NULL AND cantidad_objetivo IS NULL");
    }

    private void configurar(String nombre, String tipo, int objetivo) {
        jdbc.update("UPDATE logro SET tipo_criterio = ?, cantidad_objetivo = ? WHERE lower(trim(nombre)) = ? AND tipo_criterio IS NULL AND cantidad_objetivo IS NULL",
                tipo, objetivo, nombre);
    }
}

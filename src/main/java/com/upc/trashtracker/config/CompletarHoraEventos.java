package com.upc.trashtracker.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Completa eventos anteriores a HU033 sin alterar las horas ya elegidas. */
@Component
public class CompletarHoraEventos {
    private final JdbcTemplate jdbc;

    public CompletarHoraEventos(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void completar() {
        jdbc.update("UPDATE evento SET hora = ? WHERE hora IS NULL",
                java.sql.Time.valueOf("09:00:00"));
    }
}

package com.upc.trashtracker.config;

import com.upc.trashtracker.repositorio.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Carga data.sql solo cuando la base esta vacia (sin usuarios).
 * Asi, con ddl-auto=update, los datos de prueba que se borren no reaparecen en cada reinicio.
 * Se desactiva con APP_DATOS_PRUEBA=false.
 */
@Slf4j
@Component
public class CargaDatosPrueba implements ApplicationRunner {
    private final DataSource dataSource;
    private final UsuarioRepository usuarios;
    private final boolean activo;

    public CargaDatosPrueba(DataSource dataSource, UsuarioRepository usuarios,
                            @Value("${app.datos-prueba:true}") boolean activo) {
        this.dataSource = dataSource;
        this.usuarios = usuarios;
        this.activo = activo;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!activo || usuarios.count() > 0) {
            return;
        }
        log.info("Base vacia: cargando datos de prueba (data.sql)");
        new ResourceDatabasePopulator(new ClassPathResource("data.sql")).execute(dataSource);
    }
}

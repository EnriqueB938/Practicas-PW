package es.uco.pw.helloworld.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public abstract class AbstractRepository {
    protected JdbcTemplate jdbcTemplate;
    protected Properties sqlQueries;

    public AbstractRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.sqlQueries = new Properties();
        cargarConsultas();
    }

    private void cargarConsultas() {
        // Cargo el archivo directamente desde el classpath de recursos (src/main/resources/db/sql.properties)
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db/sql.properties")) {
            if (input == null) {
                System.err.println("=== ERROR: No he encontrado el archivo db/sql.properties en el classpath ===");
                return;
            }
            sqlQueries.load(input);
            System.out.println("=== CONSULTAS SQL CARGADAS CORRECTAMENTE DESDE sql.properties ===");
        } catch (IOException e) {
            System.err.println("=== ERROR Leyendo el archivo sql.properties ===");
            e.printStackTrace();
        }
    }
}
package es.uco.pw.helloworld.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

public abstract class AbstractRepository {
    protected JdbcTemplate jdbcTemplate;
    protected Properties sqlQueries;
    protected String sqlQueriesFileName;

    public AbstractRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.sqlQueries = new Properties();
        this.sqlQueriesFileName = "./src/main/resources/db/sql.properties";
        createProperties();
    }

    private void createProperties() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(new File(sqlQueriesFileName)));
            sqlQueries.load(reader);
        } catch (IOException e) {
            System.err.println("Error creando el objeto properties para las consultas SQL");
            e.printStackTrace();
        }
    }
}
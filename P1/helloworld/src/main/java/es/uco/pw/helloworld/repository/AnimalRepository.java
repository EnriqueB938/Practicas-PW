package es.uco.pw.helloworld.repository;

import es.uco.pw.helloworld.model.domain.Animal;
import es.uco.pw.helloworld.model.EstadoSalud;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class AnimalRepository extends AbstractRepository {

    public AnimalRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
    }

    public List<Animal> findAllAnimals() {
        try {
            String query = sqlQueries.getProperty("select-findAllAnimals");
            if (query != null) {
                return jdbcTemplate.query(query, new RowMapper<Animal>() {
                    @Override
                    public Animal mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        Animal animal = new Animal();
                        animal.setId(rs.getLong("id"));
                        animal.setCodigoRegistro(rs.getString("codigo_registro"));
                        animal.setEspecie(rs.getString("especie"));
                        animal.setRaza(rs.getString("raza"));
                        animal.setNombre(rs.getString("nombre"));
                        animal.setEdad(rs.getInt("edad"));
                        animal.setEstadoSalud(EstadoSalud.valueOf(rs.getString("estado_salud")));
                        return animal;
                    }
                });
            }
        } catch (DataAccessException exception) {
            System.err.println("=== ERROR AL RECUPERAR ANIMALES DE MYSQL ===");
            exception.printStackTrace();
        }
        return null;
    }

    public boolean addAnimal(Animal animal) {
        try {
            String query = sqlQueries.getProperty("insert-addAnimal");
            System.out.println("=== CONSULTA SQL A EJECUTAR: " + query + " ===");

            if (query != null) {
                String estadoStr = (animal.getEstadoSalud() != null) ? animal.getEstadoSalud().name() : "SANO";

                System.out.println("=== DATOS A INSERTAR ===");
                System.out.println("Código: " + animal.getCodigoRegistro());
                System.out.println("Especie: " + animal.getEspecie());
                System.out.println("Raza: " + animal.getRaza());
                System.out.println("Nombre: " + animal.getNombre());
                System.out.println("Edad: " + animal.getEdad());
                System.out.println("Estado Salud: " + estadoStr);

                int result = jdbcTemplate.update(query,
                        animal.getCodigoRegistro(),
                        animal.getEspecie(),
                        animal.getRaza(),
                        animal.getNombre(),
                        animal.getEdad(),
                        estadoStr);

                System.out.println("=== FILAS AFECTADAS EN MYSQL: " + result + " ===");
                return result > 0;
            } else {
                System.err.println("=== ERROR: La clave 'insert-addAnimal' devolvió null. Comprueba sql.properties ===");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("=== ERROR EN LA EXCEPCIÓN DE MYSQL AL INSERTAR ===");
            exception.printStackTrace();
            return false;
        }
    }
}
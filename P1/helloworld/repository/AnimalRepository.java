package es.uco.pw.helloworld.repository;

import es.uco.pw.helloworld.model.Animal;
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

    // Ejecuta el SELECT leyendo la clave "select-findAllAnimals"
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
                        // Convierte el texto de la BBDD al enumerado de Java
                        animal.setEstadoSalud(EstadoSalud.valueOf(rs.getString("estado_salud")));
                        return animal;
                    }
                });
            } else {
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("No se han podido recuperar los animales");
            exception.printStackTrace();
            return null;
        }
    }

    // Ejecuta el INSERT leyendo la clave "insert-addAnimal"
    public boolean addAnimal(Animal animal) {
        try {
            String query = sqlQueries.getProperty("insert-addAnimal");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                        animal.getCodigoRegistro(),
                        animal.getEspecie(),
                        animal.getRaza(),
                        animal.getNombre(),
                        animal.getEdad(),
                        animal.getEstadoSalud().toString());
                return result > 0;
            } else {
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("No se ha podido insertar el animal en la base de datos");
            exception.printStackTrace();
            return false;
        }
    }
}
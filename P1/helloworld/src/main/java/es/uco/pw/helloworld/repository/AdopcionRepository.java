package es.uco.pw.helloworld.repository;

import es.uco.pw.helloworld.model.domain.AdopcionDTO;
import es.uco.pw.helloworld.model.domain.FallecimientoDTO;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AdopcionRepository extends AbstractRepository {

    public AdopcionRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
    }

    // Uso @Transactional porque hago dos INSERTs seguidos. Si falla el segundo, el primero se deshace.
    @Transactional
    public boolean addAdopcion(AdopcionDTO adopcionDTO) {
        try {
            String queryAdoptante = sqlQueries.getProperty("insert-adoptante");
            String queryAdopcion = sqlQueries.getProperty("insert-adopcion");

            if (queryAdoptante != null && queryAdopcion != null) {
                // 1. Inserto o actualizo el adoptante
                jdbcTemplate.update(queryAdoptante,
                        adopcionDTO.getDniAdoptante(),
                        adopcionDTO.getNombre(),
                        adopcionDTO.getApellidos(),
                        adopcionDTO.getDireccion(),
                        adopcionDTO.getFechaNacimiento(),
                        adopcionDTO.getTelefono());

                // 2. Inserto la adopción (uso la fecha actual como fecha de inicio)
                int result = jdbcTemplate.update(queryAdopcion,
                        LocalDate.now(),
                        adopcionDTO.getCodigoAnimal(),
                        adopcionDTO.getDniAdoptante());

                return result > 0;
            }
            return false;
        } catch (DataAccessException exception) {
            System.err.println("=== ERROR AL REGISTRAR LA ADOPCIÓN EN MYSQL ===");
            exception.printStackTrace();
            return false;
        }
    }

    public List<AdopcionDTO> findAllAdopciones() {
        try {
            String query = sqlQueries.getProperty("select-findAllAdopciones");
            if (query != null) {
                return jdbcTemplate.query(query, new RowMapper<AdopcionDTO>() {
                    @Override
                    public AdopcionDTO mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        AdopcionDTO dto = new AdopcionDTO();
                        // Mapeo la fecha convirtiendo el Date de SQL a LocalDate de Java
                        dto.setFecha(rs.getDate("fecha") != null ? rs.getDate("fecha").toLocalDate() : null);
                        dto.setNombreAnimal(rs.getString("nombreAnimal"));
                        dto.setEspecie(rs.getString("especie"));
                        dto.setDniAdoptante(rs.getString("dniAdoptante"));
                        dto.setEstado(rs.getString("estado"));
                        return dto;
                    }
                });
            }
        } catch (DataAccessException exception) {
            System.err.println("=== ERROR AL RECUPERAR LAS ADOPCIONES ===");
            exception.printStackTrace();
        }
        return null;
    }
    
    public List<AdopcionDTO> findAdopcionesByDni(String dni) {
        try {
            String query = sqlQueries.getProperty("select-findAdopcionesByDni");
            if (query != null) {
                // Le pasamos el 'dni' como parámetro al final del jdbcTemplate.query
                return jdbcTemplate.query(query, new RowMapper<AdopcionDTO>() {
                    @Override
                    public AdopcionDTO mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        AdopcionDTO dto = new AdopcionDTO();
                        dto.setFecha(rs.getDate("fecha") != null ? rs.getDate("fecha").toLocalDate() : null);
                        dto.setNombreAnimal(rs.getString("nombreAnimal"));
                        dto.setEspecie(rs.getString("especie"));
                        dto.setDniAdoptante(rs.getString("dniAdoptante"));
                        dto.setEstado(rs.getString("estado"));
                        return dto;
                    }
                }, dni);
            }
        } catch (DataAccessException exception) {
            System.err.println("=== ERROR AL RECUPERAR ADOPCIONES POR DNI ===");
            exception.printStackTrace();
        }
        return new ArrayList<>(); // Devuelvo lista vacía si falla para no romper el HTML
    }

    // Uso @Transactional para asegurar que tanto el animal como la adopción se actualizan a la vez
    @Transactional
    public boolean registrarFallecimiento(FallecimientoDTO fallecimientoDTO) {
        try {
            String queryAnimal = sqlQueries.getProperty("update-fallecimiento-animal");
            String queryAdopcion = sqlQueries.getProperty("update-fallecimiento-adopcion");

            if (queryAnimal != null && queryAdopcion != null) {
                // 1. Registro la fecha de fallecimiento en el animal
                int filasAnimal = jdbcTemplate.update(queryAnimal, 
                        fallecimientoDTO.getFechaFallecimiento(), 
                        fallecimientoDTO.getCodigoAnimal());
                
                // 2. Si el animal existía y se actualizó, finalizo su adopción activa
                if (filasAnimal > 0) {
                    jdbcTemplate.update(queryAdopcion, fallecimientoDTO.getCodigoAnimal());
                    return true;
                }
            }
            return false;
        } catch (DataAccessException exception) {
            System.err.println("=== ERROR AL REGISTRAR EL FALLECIMIENTO EN MYSQL ===");
            exception.printStackTrace();
            return false;
        }
    }
}
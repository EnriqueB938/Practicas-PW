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


    // Comprueba si existe un administrativo con ese identificador.
    public boolean existsAdministrativo(Long administrativoId)
    {
        try
        {
            String query = sqlQueries.getProperty("select-countAdministrativoById");
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, administrativoId);
            return count != null && count > 0;
        }
        catch (DataAccessException exception)
        {
            return false;
        }
    }

    // Comprueba que el animal existe, no ha fallecido y no tiene una adopcion activa.
    public boolean isAnimalDisponible(String codigoAnimal)
    {
        try
        {
            String query = sqlQueries.getProperty("select-animalDisponibleParaAdopcion");
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, codigoAnimal);
            return count != null && count > 0;
        }
        catch (DataAccessException exception)
        {
            return false;
        }
    }

    // Registra una adopcion indicando el administrativo responsable.
    @Transactional
    public boolean addAdopcion(AdopcionDTO adopcionDTO, Long administrativoId)
    {
        try
        {
            String queryAdoptante = sqlQueries.getProperty("insert-adoptante");
            String queryAdopcion = sqlQueries.getProperty("insert-adopcion-api");

            if (queryAdoptante == null || queryAdopcion == null)
            {
                return false;
            }

            jdbcTemplate.update(queryAdoptante,
                    adopcionDTO.getDniAdoptante(),
                    adopcionDTO.getNombre(),
                    adopcionDTO.getApellidos(),
                    adopcionDTO.getDireccion(),
                    adopcionDTO.getFechaNacimiento(),
                    adopcionDTO.getTelefono());

            int result = jdbcTemplate.update(queryAdopcion,
                    LocalDate.now(),
                    adopcionDTO.getCodigoAnimal(),
                    adopcionDTO.getDniAdoptante(),
                    administrativoId);

            return result > 0;
        }
        catch (DataAccessException exception)
        {
            System.err.println("Error al registrar la adopcion mediante la API");
            exception.printStackTrace();
            return false;
        }
    }

    // Obtiene las adopciones posteriores a una fecha.
    public List<AdopcionDTO> findAdopcionesPosterioresAFecha(LocalDate fecha)
    {
        try
        {
            String query = sqlQueries.getProperty("select-adopcionesPosterioresAFecha");
            return jdbcTemplate.query(query, (rs, rowNumber) -> mapAdopcion(rs), fecha);
        }
        catch (DataAccessException exception)
        {
            exception.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Obtiene las adopciones activas de una persona.
    public List<AdopcionDTO> findAdopcionesActivasByDni(String dni)
    {
        try
        {
            String query = sqlQueries.getProperty("select-adopcionesActivasByDni");
            return jdbcTemplate.query(query, (rs, rowNumber) -> mapAdopcion(rs), dni);
        }
        catch (DataAccessException exception)
        {
            exception.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Obtiene las adopciones finalizadas por fallecimiento de una persona.
    public List<AdopcionDTO> findAdopcionesFinalizadasPorFallecimientoByDni(String dni)
    {
        try
        {
            String query = sqlQueries.getProperty("select-adopcionesFinalizadasPorFallecimientoByDni");
            return jdbcTemplate.query(query, (rs, rowNumber) -> mapAdopcion(rs), dni);
        }
        catch (DataAccessException exception)
        {
            exception.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Obtiene todas las adopciones tramitadas por un administrativo.
    public List<AdopcionDTO> findAdopcionesByAdministrativo(Long administrativoId)
    {
        try
        {
            String query = sqlQueries.getProperty("select-adopcionesByAdministrativo");
            return jdbcTemplate.query(query, (rs, rowNumber) -> mapAdopcion(rs), administrativoId);
        }
        catch (DataAccessException exception)
        {
            exception.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Convierte una fila de la consulta SQL en un AdopcionDTO.
    private AdopcionDTO mapAdopcion(ResultSet rs) throws SQLException
    {
        AdopcionDTO dto = new AdopcionDTO();
        dto.setFecha(rs.getDate("fecha") != null ? rs.getDate("fecha").toLocalDate() : null);
        dto.setCodigoAnimal(rs.getString("codigoAnimal"));
        dto.setNombreAnimal(rs.getString("nombreAnimal"));
        dto.setEspecie(rs.getString("especie"));
        dto.setDniAdoptante(rs.getString("dniAdoptante"));
        dto.setNombre(rs.getString("nombre"));
        dto.setApellidos(rs.getString("apellidos"));
        dto.setDireccion(rs.getString("direccion"));
        dto.setFechaNacimiento(rs.getDate("fechaNacimiento") != null ? rs.getDate("fechaNacimiento").toLocalDate() : null);
        dto.setTelefono(rs.getString("telefono"));
        dto.setEstado(rs.getString("estado"));
        return dto;
    }
}
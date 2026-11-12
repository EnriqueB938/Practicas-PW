package es.uco.pw.helloworld.repository;

import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.model.domain.IngresoDTO;
import es.uco.pw.helloworld.model.domain.RecintoDTO;
import es.uco.pw.helloworld.model.domain.VeterinarioDTO;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;

@Repository
public class AnimalRepository extends AbstractRepository {

    public AnimalRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
    }

    public List<AnimalDTO> findAllAnimals() {
        try {
            String query = sqlQueries.getProperty("select-findAllAnimals");
            if (query != null) {
                return jdbcTemplate.query(query, new RowMapper<AnimalDTO>() {
                    @Override
                    public AnimalDTO mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        AnimalDTO animal = new AnimalDTO();
                        animal.setCodigoRegistro(rs.getString("codigo_registro"));
                        animal.setEspecie(rs.getString("especie"));
                        animal.setRaza(rs.getString("raza"));
                        animal.setNombre(rs.getString("nombre"));
                        animal.setEdad(rs.getInt("edad"));
                        animal.setEstadoSalud((rs.getString("estado_salud")));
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

    public boolean addAnimal(AnimalDTO animal) {
        try {
            String query = sqlQueries.getProperty("insert-addAnimal");
            System.out.println("=== CONSULTA SQL A EJECUTAR: " + query + " ===");

            if (query != null) {
                String estadoStr = (animal.getEstadoSalud() != null) ? animal.getEstadoSalud() : "SANO";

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
    
    public List<RecintoDTO> findAllRecintos() {
    try {
        String query = sqlQueries.getProperty("select-findAllRecintos");
        if (query != null) {
            return jdbcTemplate.query(query, new RowMapper<RecintoDTO>() {
                @Override
                public RecintoDTO mapRow(ResultSet rs, int rowNumber) throws SQLException {
                    RecintoDTO dto = new RecintoDTO();
                    dto.setNombre(rs.getString("nombre"));
                    dto.setUbicacion(rs.getString("ubicacion"));
                    dto.setCapacidadMaxima(rs.getInt("capacidadMaxima"));
                    dto.setCapacidadActual(rs.getInt("capacidadActual"));
                    return dto;
                }
            });
        }
    } catch (DataAccessException exception) {
        System.err.println("=== ERROR AL RECUPERAR RECINTOS ===");
        exception.printStackTrace();
    }
    return new java.util.ArrayList<>();
}

public List<AnimalDTO> findAnimalesByRecinto(Long idRecinto) {
        try {
            String query = sqlQueries.getProperty("select-findAnimalesByRecinto");
            if (query != null) {
                return jdbcTemplate.query(query, new RowMapper<AnimalDTO>() {
                    @Override
                    public AnimalDTO mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        AnimalDTO dto = new AnimalDTO();
                        dto.setCodigoRegistro(rs.getString("codigo_registro"));
                        dto.setEspecie(rs.getString("especie"));
                        dto.setRaza(rs.getString("raza"));
                        dto.setNombre(rs.getString("nombre"));
                        dto.setEdad(rs.getInt("edad"));
                        dto.setEstadoSalud(rs.getString("estado_salud"));
                        return dto;
                    }
                }, idRecinto); // Pasamos el ID del recinto a la consulta SQL
            }
        } catch (DataAccessException exception) {
            System.err.println("=== ERROR AL RECUPERAR ANIMALES POR RECINTO ===");
            exception.printStackTrace();
        }
        return new java.util.ArrayList<>();
    }
    @Transactional
    public boolean saveIngreso(IngresoDTO ingreso) {
        try {
            String sqlInsert = sqlQueries.getProperty("insert-ingreso");
            String sqlUpdate = sqlQueries.getProperty("update-veterinarioAnimal");
            
            // 1. Guardar el ingreso
            jdbcTemplate.update(sqlInsert, 
                ingreso.getCodigoAnimal(), 
                ingreso.getFechaIngreso(), 
                ingreso.getFechaSalida(), 
                ingreso.getMedicacion());
                
            // 2. Asignar el veterinario al animal
            jdbcTemplate.update(sqlUpdate, 
                ingreso.getVeterinarioId(), 
                ingreso.getCodigoAnimal());
                
            return true;
        } catch (Exception e) {
            System.err.println("=== ERROR AL GUARDAR EL INGRESO ===");
            e.printStackTrace();
            return false;
        }
    }

    public List<IngresoDTO> findAllIngresos() {
        try {
            String query = sqlQueries.getProperty("select-findAllIngresos");
            return jdbcTemplate.query(query, new org.springframework.jdbc.core.RowMapper<IngresoDTO>() {
                @Override
                public IngresoDTO mapRow(ResultSet rs, int rowNumber) throws SQLException {
                    IngresoDTO dto = new IngresoDTO();
                    dto.setFechaIngreso(rs.getDate("fecha_llegada") != null ? rs.getDate("fecha_llegada").toLocalDate() : null);
                    dto.setFechaSalida(rs.getDate("fecha_salida") != null ? rs.getDate("fecha_salida").toLocalDate() : null);
                    dto.setMedicacion(rs.getString("medicacion"));
                    dto.setVeterinario(rs.getString("veterinario"));
                    return dto;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    public List<VeterinarioDTO> findAllVeterinarios() {
        try {
            String query = sqlQueries.getProperty("select-findAllVeterinarios");
            return jdbcTemplate.query(query, new org.springframework.jdbc.core.RowMapper<VeterinarioDTO>() {
                @Override
                public VeterinarioDTO mapRow(ResultSet rs, int rowNumber) throws SQLException {
                    VeterinarioDTO dto = new VeterinarioDTO();
                    dto.setId(rs.getLong("id"));
                    dto.setNombre(rs.getString("nombre"));
                    dto.setApellidos(rs.getString("apellidos"));
                    return dto;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

}
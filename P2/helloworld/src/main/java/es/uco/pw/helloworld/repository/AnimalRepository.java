package es.uco.pw.helloworld.repository;

import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.model.domain.HistorialClinicoDTO;
import es.uco.pw.helloworld.model.domain.IngresoDTO;
import es.uco.pw.helloworld.model.domain.IngresoHospital;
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
public class AnimalRepository extends AbstractRepository 
{

    public AnimalRepository(JdbcTemplate jdbcTemplate) 
    {
        super(jdbcTemplate);
    }

    public List<AnimalDTO> findAllAnimals() 
    {
        try 
        {
            String query = sqlQueries.getProperty("select-findAllAnimals");
            if (query != null) 
            {
                return jdbcTemplate.query(query, new RowMapper<AnimalDTO>() 
                {
                    @Override
                    public AnimalDTO mapRow(ResultSet rs, int rowNumber) throws SQLException 
                    {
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
        } 
        catch (DataAccessException exception) 
        {
            System.err.println("=== ERROR AL RECUPERAR ANIMALES DE MYSQL ===");
            exception.printStackTrace();
        }
        return null;
    }

    @Transactional
    public boolean addAnimal(AnimalDTO animal, String recintoSeleccionado) 
    {
        try 
        {
            String query = sqlQueries.getProperty("insert-addAnimal");
            String estadoStr = (animal.getEstadoSalud() != null) ? animal.getEstadoSalud() : "SANO";

            Long idRecinto = null;
            if ("HOSPITAL".equals(recintoSeleccionado) || "REQUIERE_ATENCION_VETERINARIA".equals(estadoStr)) 
            {
                idRecinto = jdbcTemplate.queryForObject(sqlQueries.getProperty("select-findHospitalId"), Long.class);
            } 
            else if (recintoSeleccionado != null && !recintoSeleccionado.isEmpty()) 
            {
                idRecinto = Long.parseLong(recintoSeleccionado);
            }

            int result = jdbcTemplate.update(query, animal.getCodigoRegistro(), animal.getEspecie(), animal.getRaza(), animal.getNombre(), animal.getEdad(), estadoStr, idRecinto);

            if (result > 0) 
            {
                jdbcTemplate.update(sqlQueries.getProperty("insert-historialClinico"), animal.getCodigoRegistro());
                if (idRecinto != null) 
                {
                    jdbcTemplate.update(sqlQueries.getProperty("update-recintoCapacidad"), idRecinto);
                }
                return true;
            }
            return false;
        } 
        catch (Exception exception) 
        {
            System.err.println("=== ERROR AL INSERTAR ANIMAL ===");
            exception.printStackTrace();
            return false;
        }
    }
    
    public List<RecintoDTO> findAllRecintos() 
    {
    try 
    {
        String query = sqlQueries.getProperty("select-findAllRecintos");
        if (query != null) 
        {
            return jdbcTemplate.query(query, new RowMapper<RecintoDTO>() 
            {
                @Override
                public RecintoDTO mapRow(ResultSet rs, int rowNumber) throws SQLException 
                {
                    RecintoDTO dto = new RecintoDTO();
                    dto.setId(rs.getLong("id"));
                    dto.setNombre(rs.getString("nombre"));
                    dto.setUbicacion(rs.getString("ubicacion"));
                    dto.setCapacidadMaxima(rs.getInt("capacidadMaxima"));
                    dto.setCapacidadActual(rs.getInt("capacidadActual"));
                    return dto;
                }
            });
        }
    } 
    catch (DataAccessException exception) 
    {
        System.err.println("=== ERROR AL RECUPERAR RECINTOS ===");
        exception.printStackTrace();
    }
    return new java.util.ArrayList<>();
}

    public List<AnimalDTO> findAnimalesByRecinto(Long idRecinto) 
    {
        try 
        {
            String query = sqlQueries.getProperty("select-findAnimalesByRecinto");
            if (query != null) 
            {
                return jdbcTemplate.query(query, new RowMapper<AnimalDTO>() 
                {
                    @Override
                    public AnimalDTO mapRow(ResultSet rs, int rowNumber) throws SQLException 
                    {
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
        } 
        catch (DataAccessException exception) 
        {
            System.err.println("=== ERROR AL RECUPERAR ANIMALES POR RECINTO ===");
            exception.printStackTrace();
        }
        return new java.util.ArrayList<>();
    }

    @Transactional
    public boolean saveIngreso(IngresoDTO ingreso) 
    {
        try 
        {
            String sqlInsert = sqlQueries.getProperty("insert-ingreso");
            String sqlUpdate = sqlQueries.getProperty("update-veterinarioAnimal");
            
            jdbcTemplate.update(sqlInsert, ingreso.getCodigoAnimal(), ingreso.getFechaIngreso(), ingreso.getFechaSalida(), ingreso.getMedicacion());
            jdbcTemplate.update(sqlUpdate, ingreso.getVeterinarioId(), ingreso.getCodigoAnimal());
                
            return true;
        } 
        catch (Exception e) 
        {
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
    public List<IngresoHospital> findAllHospitalizados() {
        try {
            String query = sqlQueries.getProperty("select-findHospitalizados");
            return jdbcTemplate.query(query, new RowMapper<IngresoHospital>() {
                @Override
                public IngresoHospital mapRow(ResultSet rs, int rowNumber) throws SQLException {
                    IngresoHospital dto = new IngresoHospital();
                    dto.setCodigoAnimal(rs.getLong("codigoAnimal"));
                    dto.setNombreAnimal(rs.getString("nombreAnimal"));
                    dto.setEspecieAnimal(rs.getString("especieAnimal"));
                    dto.setFechaIngreso(rs.getDate("fechaIngreso") != null ? rs.getDate("fechaIngreso").toLocalDate() : null);
                    dto.setDiasIngresado(rs.getInt("diasIngresado"));
                    return dto;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    public List<AnimalDTO> findAnimalesByVeterinario(Long veterinarioId) {
        try {
            String query = sqlQueries.getProperty("select-findAnimalesByVeterinario");
            return jdbcTemplate.query(query, new RowMapper<AnimalDTO>() {
                @Override
                public AnimalDTO mapRow(ResultSet rs, int rowNumber) throws SQLException {
                    AnimalDTO dto = new AnimalDTO();
                    dto.setCodigoRegistro(rs.getString("codigo_registro"));
                    dto.setNombre(rs.getString("nombre"));
                    dto.setEspecie(rs.getString("especie"));
                    dto.setEstadoSalud(rs.getString("estado_salud"));
                    dto.setMedicacion(rs.getString("medicacion"));
                    return dto;
                }
            }, veterinarioId);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<VeterinarioDTO> findAllVeterinarios() 
    {
        try 
        {
            String query = sqlQueries.getProperty("select-findAllVeterinarios");
            return jdbcTemplate.query(query, new org.springframework.jdbc.core.RowMapper<VeterinarioDTO>() 
            {
                @Override
                public VeterinarioDTO mapRow(ResultSet rs, int rowNumber) throws SQLException 
                {
                    VeterinarioDTO dto = new VeterinarioDTO();
                    dto.setId(rs.getLong("id"));
                    dto.setNombre(rs.getString("nombre"));
                    dto.setApellidos(rs.getString("apellidos"));
                    return dto;
                }
            });
        } 
        catch (Exception e) 
        {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Obtiene los animales que están actualmente en el refugio
     *
     * @return Lista de animales presentes en el refugio
     */
    public List<AnimalDTO> findAnimalesEnRefugio() 
    {
        try 
        {
            String query = sqlQueries.getProperty("select-findAnimalesEnRefugio");
            return jdbcTemplate.query(query, (rs, rowNum) -> 
            {
                AnimalDTO animal = new AnimalDTO();
                animal.setCodigoRegistro(rs.getString("codigo_registro"));
                animal.setEspecie(rs.getString("especie"));
                animal.setRaza(rs.getString("raza"));
                animal.setNombre(rs.getString("nombre"));
                animal.setEdad(rs.getInt("edad"));
                animal.setEstadoSalud(rs.getString("estado_salud"));
                return animal;
            });
        } 
        catch (DataAccessException e) 
        {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Comprueba si existe un animal con el código de registro indicado
     *
     * @param codigoRegistro Código único del animal
     * @return true si existe, false en caso contrario
     */
    public boolean existsAnimal(String codigoRegistro) 
    {
        String query = sqlQueries.getProperty("select-countAnimalByCodigo");
        Integer count = jdbcTemplate.queryForObject(query, Integer.class, codigoRegistro);
        return count != null && count > 0;
    }

    /**
     * Crea un nuevo animal sin asignarlo a ningún recinto y genera su historial clínico
     *
     * @param animal Datos del animal a registrar
     * @return true si se insertó correctamente, false en caso contrario
     */
    @Transactional
    public boolean addAnimalSinRecinto(AnimalDTO animal) 
    {
        try 
        {
            String query = sqlQueries.getProperty("insert-addAnimal");
            String estadoStr = (animal.getEstadoSalud() != null) ? animal.getEstadoSalud() : "SANO";
            int result = jdbcTemplate.update(query, animal.getCodigoRegistro(), animal.getEspecie(), animal.getRaza(), animal.getNombre(), animal.getEdad(), estadoStr, null);

            if (result > 0) 
            {
                jdbcTemplate.update(sqlQueries.getProperty("insert-historialClinico"), animal.getCodigoRegistro());
                return true;
            }
            return false;
        } 
        catch (Exception e) 
        {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Crea un nuevo recinto vacío 
     *
     * @param recinto Datos del recinto a registrar
     * @return true si se insertó correctamente, false en caso contrario
     */
    public boolean addRecinto(RecintoDTO recinto) 
    {
        try 
        {
            String query = sqlQueries.getProperty("insert-addRecinto");
            int rows = jdbcTemplate.update(query,
                    recinto.getNombre(),
                    recinto.getUbicacion(),
                    recinto.getCapacidadMaxima());
            return rows > 0;
        } 
        catch (Exception e) 
        {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Obtiene el historial clínico completo de un animal
     *
     * @param codigoRegistro Código único del animal
     * @return HistorialClinicoDTO o null si el animal no existe
     */
    public HistorialClinicoDTO findHistorialByAnimal(String codigoRegistro) 
    {
        if (!existsAnimal(codigoRegistro)) 
        {
            return null;
        }

        String veterinario = "Sin asignar";
        try 
        {
            String sqlVet = sqlQueries.getProperty("select-findVeterinarioByAnimal");
            List<String> vets = jdbcTemplate.queryForList(sqlVet, String.class, codigoRegistro);
            if (!vets.isEmpty() && vets.get(0) != null) 
            {
                veterinario = vets.get(0);
            }
        } 
        catch (Exception e) 
        {
            e.printStackTrace();
        }

        List<IngresoDTO> ingresos = new ArrayList<>();
        try 
        {
            String sqlIngresos = sqlQueries.getProperty("select-findIngresosByAnimal");
            ingresos = jdbcTemplate.query(sqlIngresos, (rs, rowNum) -> 
            {
                IngresoDTO dto = new IngresoDTO();
                dto.setCodigoAnimal(codigoRegistro);
                dto.setFechaIngreso(rs.getDate("fecha_llegada") != null ? rs.getDate("fecha_llegada").toLocalDate() : null);
                dto.setFechaSalida(rs.getDate("fecha_salida") != null ? rs.getDate("fecha_salida").toLocalDate() : null);
                dto.setMedicacion(rs.getString("medicacion"));
                dto.setVeterinario(rs.getString("veterinario"));
                return dto;
            }, codigoRegistro);
        } 
        catch (Exception e) 
        {
            e.printStackTrace();
        }
        return new HistorialClinicoDTO(codigoRegistro, veterinario, ingresos);
    }

    /**
     * Busca un animal por su código de registro
     *
     * @param codigoRegistro Código único del animal
     * @return AnimalDTO si existe, o null si no se encuentra
     */
    public AnimalDTO findAnimalByCodigo(String codigoRegistro) 
    {
        try 
        {
            String query = sqlQueries.getProperty("select-findAnimalByCodigo");
            List<AnimalDTO> lista = jdbcTemplate.query(query, (rs, rowNum) -> 
            {
                AnimalDTO animal = new AnimalDTO();
                animal.setCodigoRegistro(rs.getString("codigo_registro"));
                animal.setEspecie(rs.getString("especie"));
                animal.setRaza(rs.getString("raza"));
                animal.setNombre(rs.getString("nombre"));
                animal.setEdad(rs.getInt("edad"));
                animal.setEstadoSalud(rs.getString("estado_salud"));
                Object idRecinto = rs.getObject("id_recinto");
                animal.setRecintoId(idRecinto != null ? idRecinto.toString() : null);
                return animal;
            }, codigoRegistro);
            return lista.isEmpty() ? null : lista.get(0);
        } 
        catch (DataAccessException e) 
        {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Actualiza los campos de información de un animal, excepto su codigo de registro
     *
     * @param animal Datos actualizados del animal
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean updateAnimalInfo(AnimalDTO animal) 
    {
        try 
        {
            String query = sqlQueries.getProperty("update-animalInfo");
            int rows = jdbcTemplate.update(query, animal.getEspecie(), animal.getRaza(), animal.getNombre(), animal.getEdad(), animal.getEstadoSalud(), animal.getCodigoRegistro());
            return rows > 0;
        } 
        catch (DataAccessException e) 
        {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Reemplaza el tratamiento médico de un animal
     *
     * @param codigoRegistro Código único del animal
     * @param medicacion     Nuevo tratamiento médico
     * @return true si tenía un ingreso activo y se actualizó, false en caso contrario
     */
    public boolean updateTratamientoVigente(String codigoRegistro, String medicacion) 
    {
        try 
        {
            String query = sqlQueries.getProperty("update-tratamientoVigente");
            int rows = jdbcTemplate.update(query, medicacion, codigoRegistro);
            return rows > 0;
        } 
        catch (DataAccessException e) 
        {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Comprueba si existe un veterinario con ese id concreto
     *
     * @param veterinarioId Identificador del veterinario
     * @return true si existe, false en caso contrario
     */
    public boolean existsVeterinario(Long veterinarioId) 
    {
        String query = sqlQueries.getProperty("select-countVeterinarioById");
        Integer count = jdbcTemplate.queryForObject(query, Integer.class, veterinarioId);
        return count != null && count > 0;
    }

    /**
     * Cambia el veterinario asignado en el historial clinico de un animal
     *
     * @param codigoRegistro Código único del animal
     * @param veterinarioId  Identificador del nuevo veterinario
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean updateVeterinarioAnimal(String codigoRegistro, Long veterinarioId) 
    {
        try 
        {
            String query = sqlQueries.getProperty("update-veterinarioAnimal");
            int rows = jdbcTemplate.update(query, veterinarioId, codigoRegistro);
            return rows > 0;
        } 
        catch (DataAccessException e) 
        {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Obtiene el id del recinto correspondiente al hospital 
     *
     * @return ID del hospital o null si no existe
     */
    public Long findHospitalId() 
    {
        try 
        {
            return jdbcTemplate.queryForObject(sqlQueries.getProperty("select-findHospitalId"), Long.class);
        } 
        catch (Exception e) 
        {
            return null;
        }
    }

    /**
     * Busca un recinto por su id
     *
     * @param id Identificador del recinto
     * @return RecintoDTO si existe, o null en caso contrario
     */
    public RecintoDTO findRecintoById(Long id) 
    {
        try 
        {
            String query = sqlQueries.getProperty("select-findRecintoById");
            List<RecintoDTO> lista = jdbcTemplate.query(query, (rs, rowNum) -> 
            {
                RecintoDTO dto = new RecintoDTO();
                dto.setId(rs.getLong("id"));
                dto.setNombre(rs.getString("nombre"));
                dto.setUbicacion(rs.getString("ubicacion"));
                dto.setCapacidadMaxima(rs.getInt("capacidadMaxima"));
                dto.setCapacidadActual(rs.getInt("capacidadActual"));
                return dto;
            }, id);
            return lista.isEmpty() ? null : lista.get(0);
        } 
        catch (DataAccessException e) 
        {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Cambia a un animal de recinto actualizando el origen y el destinio
     *
     * @param codigoRegistro Código único del animal
     * @param recintoOrigen  ID del recinto anterior 
     * @param recintoDestino ID del nuevo recinto
     * @return true si el cambio se realizó correctamente, false en caso contrario
     */
    @Transactional
    public boolean cambiarRecintoAnimal(String codigoRegistro, Long recintoOrigen, Long recintoDestino) 
    {
        try 
        {
            int rows = jdbcTemplate.update(sqlQueries.getProperty("update-animalRecinto"), recintoDestino, codigoRegistro);
            if (rows > 0) 
            {
                if (recintoOrigen != null) 
                {
                    jdbcTemplate.update(sqlQueries.getProperty("update-recintoCapacidadRestar"), recintoOrigen);
                }
                jdbcTemplate.update(sqlQueries.getProperty("update-recintoCapacidad"), recintoDestino);
                return true;
            }
            return false;
        } 
        catch (Exception e) 
        {
            e.printStackTrace();
            return false;
        }
    }
}
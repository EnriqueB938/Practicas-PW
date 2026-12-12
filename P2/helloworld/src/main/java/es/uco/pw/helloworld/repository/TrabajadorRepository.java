package es.uco.pw.helloworld.repository;

import es.uco.pw.helloworld.model.domain.TrabajadorDTO;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public class TrabajadorRepository extends AbstractRepository {

    public TrabajadorRepository(JdbcTemplate jdbcTemplate) 
    {
        super(jdbcTemplate);
    }

    public boolean guardarTrabajador(TrabajadorDTO t) 
    {
        if (t.getCategoria() == null) 
        {
            return false;
        }

        int rows = 0;
        switch (t.getCategoria().toUpperCase()) 
        {
            case "ADMINISTRATIVO":
                String sqlAdmin = sqlQueries.getProperty("administrativo.insert");
                rows = jdbcTemplate.update(sqlAdmin, t.getDni(), t.getNombre(), t.getApellidos(), t.getFechaNacimiento(), t.getDireccion());
                break;
            case "VETERINARIO":
                String sqlVet = sqlQueries.getProperty("veterinario.insert");
                rows = jdbcTemplate.update(sqlVet, t.getDni(), t.getNombre(), t.getApellidos(), t.getFechaNacimiento(), t.getDireccion(), t.getNumeroColegiado());
                break;
            case "MONITOR":
                String sqlMon = sqlQueries.getProperty("monitor.insert");
                rows = jdbcTemplate.update(sqlMon, t.getDni(), t.getNombre(), t.getApellidos(), t.getFechaNacimiento(), t.getDireccion());
                break;
            default:
                return false;
        }
        return rows > 0;
    }

    public List<TrabajadorDTO> obtenerTodos() 
    {
        String sql = sqlQueries.getProperty("trabajador.findAll");
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TrabajadorDTO.class));
    }

    public List<TrabajadorDTO> obtenerPorCategoria(String categoria) 
    {
        String sql = sqlQueries.getProperty("trabajador.findByCategoria");
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TrabajadorDTO.class), categoria);
    }

    public List<TrabajadorDTO> obtenerMonitores() 
    {
        String sql = sqlQueries.getProperty("trabajador.findMonitores");
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TrabajadorDTO.class));
    }

    public List<TrabajadorDTO> obtenerMonitoresPorDia(String dia) 
    {
        String sql = sqlQueries.getProperty("trabajador.findMonitoresByDia");
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TrabajadorDTO.class), dia);
    }

    public boolean existeTrabajador(String dni) 
    {
        String sql = sqlQueries.getProperty("trabajador.countByDni");
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, dni);
        return count != null && count > 0;
    }

    public int contarDiasCubiertos() 
    {
        String sql = sqlQueries.getProperty("disponibilidad.countDiasDistintos");
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    public boolean estaDiaOcupado(String dia) 
    {
        String sql = sqlQueries.getProperty("disponibilidad.isDiaOcupado");
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, dia);
        return count != null && count > 0;
    }

    @Transactional
    public boolean guardarDisponibilidad(Long monitorId, List<String> dias) 
    {
        try 
        {
            String sqlDelete = sqlQueries.getProperty("disponibilidad.deleteByMonitor");
            jdbcTemplate.update(sqlDelete, monitorId);
            
            if (dias != null && !dias.isEmpty()) 
            {
                String sqlInsert = sqlQueries.getProperty("disponibilidad.insert");
                for (String dia : dias) 
                {
                    jdbcTemplate.update(sqlInsert, monitorId, dia);
                }
            }
            return true;
        } 
        catch (Exception e) 
        {
            return false;
        }
    }

    public TrabajadorDTO validarLogin(String dni, String password) 
    {
        String sql = sqlQueries.getProperty("trabajador.login");
        
        try 
        {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(TrabajadorDTO.class), dni, password);
        } 
        catch (EmptyResultDataAccessException e)
        {
            return null;
        }
    }

    // ------------------------------------------------------------------
    // Métodos añadidos para la API REST de trabajadores (Práctica 2)
    // ------------------------------------------------------------------

    /**
     * Busca un trabajador por su DNI en las tres tablas de personal
     * (administrativos, veterinarios y monitores).
     *
     * @param dni DNI del trabajador
     * @return Trabajador con todos sus datos y su categoría, o {@code null} si no existe
     */
    public TrabajadorDTO obtenerPorDni(String dni)
    {
        String sql = sqlQueries.getProperty("trabajador.findByDni");
        List<TrabajadorDTO> resultado = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TrabajadorDTO.class), dni);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    /**
     * Comprueba si ya existe un veterinario con el número de colegiado indicado.
     *
     * @param numeroColegiado Número de colegiado a comprobar
     * @return {@code true} si el número ya está registrado
     */
    public boolean existeNumeroColegiado(String numeroColegiado)
    {
        String sql = sqlQueries.getProperty("veterinario.countByNumeroColegiado");
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, numeroColegiado);
        return count != null && count > 0;
    }

    /**
     * Obtiene los días de la semana que tienen al menos un monitor disponible.
     *
     * @return Lista de días cubiertos (sin repetidos)
     */
    public List<String> obtenerDiasCubiertos()
    {
        String sql = sqlQueries.getProperty("disponibilidad.findDiasCubiertos");
        return jdbcTemplate.queryForList(sql, String.class);
    }

    /**
     * Actualiza los datos personales de un trabajador (nombre, apellidos, fecha de
     * nacimiento y dirección). El DNI, la categoría y el número de colegiado no se modifican.
     *
     * @param t Trabajador con los datos ya actualizados; su DNI y su categoría
     *          indican qué fila y qué tabla se modifican.
     * @return {@code true} si se ha actualizado una fila
     */
    public boolean actualizarDatos(TrabajadorDTO t)
    {
        String clave;
        switch (t.getCategoria())
        {
            case "ADMINISTRATIVO":
                clave = "administrativo.update";
                break;
            case "VETERINARIO":
                clave = "veterinario.update";
                break;
            case "MONITOR":
                clave = "monitor.update";
                break;
            default:
                return false;
        }
        int rows = jdbcTemplate.update(sqlQueries.getProperty(clave),
                t.getNombre(), t.getApellidos(), t.getFechaNacimiento(), t.getDireccion(), t.getDni());
        return rows > 0;
    }

    /**
     * Obtiene los días de la semana en los que está disponible un monitor.
     *
     * @param monitorId Identificador del monitor
     * @return Lista de días asignados (vacía si no tiene ninguno)
     */
    public List<String> obtenerDiasMonitor(Long monitorId)
    {
        String sql = sqlQueries.getProperty("disponibilidad.findByMonitor");
        return jdbcTemplate.queryForList(sql, String.class, monitorId);
    }

    /**
     * Añade días de disponibilidad a un monitor, sin borrar los que ya tenía.
     * Reutiliza la consulta de inserción de la práctica 1.
     *
     * @param monitorId Identificador del monitor
     * @param dias      Días que se le añaden
     */
    @Transactional
    public void anadirDiasMonitor(Long monitorId, List<String> dias)
    {
        String sql = sqlQueries.getProperty("disponibilidad.insert");
        for (String dia : dias)
        {
            jdbcTemplate.update(sql, monitorId, dia);
        }
    }

    /**
     * Comprueba si, además del monitor indicado, hay algún otro monitor disponible un día.
     *
     * @param dia       Día de la semana
     * @param monitorId Monitor que se excluye de la comprobación
     * @return {@code true} si otro monitor cubre ese día
     */
    public boolean hayOtroMonitorElDia(String dia, Long monitorId)
    {
        String sql = sqlQueries.getProperty("disponibilidad.countOtrosMonitoresDia");
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, dia, monitorId);
        return count != null && count > 0;
    }

    /**
     * Cuenta los animales hospitalizados (con un ingreso sin fecha de salida)
     * que tiene asignados un veterinario.
     *
     * @param veterinarioId Identificador del veterinario
     * @return Número de animales hospitalizados a su cargo
     */
    public int contarHospitalizadosVeterinario(Long veterinarioId)
    {
        String sql = sqlQueries.getProperty("veterinario.countHospitalizados");
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, veterinarioId);
        return count != null ? count : 0;
    }

    /**
     * Da de baja a un veterinario (borrado lógico: se guarda la fecha de baja y se
     * conserva su historial de ingresos).
     *
     * @param veterinarioId Identificador del veterinario
     * @return {@code true} si se ha dado de baja
     */
    public boolean darDeBajaVeterinario(Long veterinarioId)
    {
        String sql = sqlQueries.getProperty("veterinario.baja");
        return jdbcTemplate.update(sql, veterinarioId) > 0;
    }

    /**
     * Da de baja a un monitor (borrado lógico). Se eliminan sus días de disponibilidad
     * para que deje de contar en el cuadrante, pero se conservan sus visitas asignadas.
     *
     * @param monitorId Identificador del monitor
     * @return {@code true} si se ha dado de baja
     */
    @Transactional
    public boolean darDeBajaMonitor(Long monitorId)
    {
        jdbcTemplate.update(sqlQueries.getProperty("disponibilidad.deleteByMonitor"), monitorId);
        return jdbcTemplate.update(sqlQueries.getProperty("monitor.baja"), monitorId) > 0;
    }
}
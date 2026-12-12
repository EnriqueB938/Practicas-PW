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
}
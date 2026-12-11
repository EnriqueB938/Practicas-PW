package es.uco.pw.helloworld.repository;

import es.uco.pw.helloworld.model.domain.*;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class VisitaRepository extends AbstractRepository 
{
    public VisitaRepository(JdbcTemplate jdbcTemplate) 
    {
        super(jdbcTemplate);
    }

    public boolean guardarCentro(CentroEducativoDTO c) 
    {
        String sql = sqlQueries.getProperty("centro.insert");
        int rows = jdbcTemplate.update(sql, c.getCodigo(), c.getNombre(), c.getDireccion(), c.getProfesorNombre(), c.getProfesorApellidos(), c.getProfesorEmail());
        return rows > 0;
    }

    public List<CentroEducativoDTO> obtenerCentros() 
    {
        String sql = sqlQueries.getProperty("centro.findAll");
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CentroEducativoDTO.class));
    }

    @Transactional
    public boolean guardarSolicitud(SolicitudVisitaDTO s) 
    {
        try 
        {
            String sqlInsert = sqlQueries.getProperty("solicitud.insert");
            KeyHolder keyHolder = new GeneratedKeyHolder();
            
            jdbcTemplate.update(connection -> 
            {
                PreparedStatement ps = connection.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, s.getCodigoCentro());
                ps.setInt(2, s.getNumeroEstudiantes());
                ps.setString(3, s.getNivelEducativo());
                return ps;
            }, keyHolder);

            Long solicitudId = keyHolder.getKey().longValue();
            
            String sqlDias = sqlQueries.getProperty("solicitud.insertDia");
            for (String dia : s.getDiasPreferidos()) 
            {
                jdbcTemplate.update(sqlDias, solicitudId, dia);
            }
            return true;
        } 
        catch (Exception e) 
        {
            return false;
        }
    }

    public List<SolicitudVisitaDTO> obtenerSolicitudesPendientes() 
    {
        String sql = sqlQueries.getProperty("solicitud.findPendientes");
        List<SolicitudVisitaDTO> solicitudes = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(SolicitudVisitaDTO.class));
        
        String sqlDias = sqlQueries.getProperty("solicitud.findDiasBySolicitud");
        for (SolicitudVisitaDTO s : solicitudes) 
        {
            List<String> dias = jdbcTemplate.queryForList(sqlDias, String.class, s.getId());
            s.setDiasPreferidos(dias);
        }
        return solicitudes;
    }

    public List<Long> obtenerMonitoresLibres(String dia) 
    {
        String sql = sqlQueries.getProperty("visita.findMonitoresLibres");
        return jdbcTemplate.queryForList(sql, Long.class, dia, dia);
    }

    @Transactional
    public void registrarAsignacion(Long solicitudId, Long monitorId, String dia) 
    {
        String sqlInsert = sqlQueries.getProperty("visita.insertAsignacion");
        jdbcTemplate.update(sqlInsert, solicitudId, monitorId, dia);
        
        String sqlUpdate = sqlQueries.getProperty("visita.updateSolicitudEstado");
        jdbcTemplate.update(sqlUpdate, "ASIGNADA", solicitudId);
    }

    public List<AsignacionVisitaDTO> obtenerVisitasActivas() 
    {
        String sql = sqlQueries.getProperty("visita.findActivas");
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(AsignacionVisitaDTO.class));
    }

    @Transactional
    public void finalizarVisita(Long asignacionId) 
    {
        String sqlFinalizar = sqlQueries.getProperty("visita.finalizar");
        jdbcTemplate.update(sqlFinalizar, asignacionId);
    }
}
package es.uco.pw.helloworld.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import es.uco.pw.helloworld.model.domain.api.CentroEducativoApiDTO;
import es.uco.pw.helloworld.model.domain.api.SolicitudVisitaApiDTO;
import es.uco.pw.helloworld.model.domain.api.VisitaAsignadaApiDTO;

/**
 * Repositorio JDBC encargado de las operaciones de acceso a datos para la API REST
 * del módulo de visitas escolares (Semana 1 y Semana 2).
 */
@Repository
public class VisitaApiRepository extends AbstractRepository {

    /**
     * Constructor que inyecta el template JDBC y carga las consultas SQL externas.
     *
     * @param jdbcTemplate Instancia de {@link JdbcTemplate} configurada por Spring.
     */
    public VisitaApiRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
    }

    /**
     * Comprueba si existe un centro educativo registrado con el código indicado.
     *
     * @param codigoCentro Código identificador del centro educativo.
     * @return {@code true} si el centro existe; {@code false} en caso contrario.
     */
    public boolean existeCentro(String codigoCentro) {
        try {
            String query = sqlQueries.getProperty("visita.api.existeCentro");
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, codigoCentro);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Comprueba si existe un monitor registrado para el identificador dado.
     *
     * @param monitorId Identificador del monitor en la base de datos.
     * @return {@code true} si el monitor existe; {@code false} en caso contrario.
     */
    public boolean existeMonitor(Long monitorId) {
        try {
            String query = sqlQueries.getProperty("visita.api.existeMonitor");
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, monitorId);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Recupera todas las visitas solicitadas por un centro educativo concreto,
     * incluyendo sus días preferibles y los datos de asignación si existen.
     *
     * @param codigoCentro Código único del centro educativo.
     * @return Lista de {@link SolicitudVisitaApiDTO} asociadas al centro.
     */
    public List<SolicitudVisitaApiDTO> findSolicitudesByCentro(String codigoCentro) {
        try {
            String query = sqlQueries.getProperty("visita.api.findSolicitudesByCentro");
            String queryDias = sqlQueries.getProperty("solicitud.findDiasBySolicitud");

            List<SolicitudVisitaApiDTO> solicitudes = jdbcTemplate.query(query, new RowMapper<SolicitudVisitaApiDTO>() {
                @Override
                public SolicitudVisitaApiDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                    SolicitudVisitaApiDTO dto = new SolicitudVisitaApiDTO();
                    dto.setId(rs.getLong("id"));
                    dto.setCodigoCentro(rs.getString("codigoCentro"));
                    dto.setNombreCentro(rs.getString("nombreCentro"));
                    dto.setNumeroEstudiantes(rs.getInt("numeroEstudiantes"));
                    dto.setNivelEducativo(rs.getString("nivelEducativo"));
                    dto.setEstado(rs.getString("estado"));
                    long monitorId = rs.getLong("monitorId");
                    dto.setMonitorId(rs.wasNull() ? null : monitorId);
                    dto.setNombreMonitor(rs.getString("nombreMonitor"));
                    dto.setDiaAsignado(rs.getString("diaAsignado"));
                    return dto;
                }
            }, codigoCentro);

            for (SolicitudVisitaApiDTO solicitud : solicitudes) {
                List<String> dias = jdbcTemplate.queryForList(queryDias, String.class, solicitud.getId());
                solicitud.setDiasPreferibles(dias);
            }

            return solicitudes;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Recupera todas las visitas asignadas a un monitor determinado.
     *
     * @param monitorId Identificador del monitor.
     * @return Lista de {@link VisitaAsignadaApiDTO} asignadas al monitor.
     */
    public List<VisitaAsignadaApiDTO> findVisitasByMonitor(Long monitorId) {
        try {
            String query = sqlQueries.getProperty("visita.api.findVisitasByMonitor");
            return jdbcTemplate.query(query, new RowMapper<VisitaAsignadaApiDTO>() {
                @Override
                public VisitaAsignadaApiDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                    VisitaAsignadaApiDTO dto = new VisitaAsignadaApiDTO();
                    dto.setId(rs.getLong("id"));
                    dto.setSolicitudId(rs.getLong("solicitudId"));
                    dto.setCodigoCentro(rs.getString("codigoCentro"));
                    dto.setNombreCentro(rs.getString("nombreCentro"));
                    dto.setNumeroEstudiantes(rs.getInt("numeroEstudiantes"));
                    dto.setNivelEducativo(rs.getString("nivelEducativo"));
                    dto.setMonitorId(rs.getLong("monitorId"));
                    dto.setNombreMonitor(rs.getString("nombreMonitor"));
                    dto.setDiaAsignado(rs.getString("diaAsignado"));
                    dto.setEstado(rs.getString("estado"));
                    return dto;
                }
            }, monitorId);
        } catch (DataAccessException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Obtiene la lista de centros educativos que han registrado al menos una solicitud de visita.
     *
     * @return Lista sin duplicados de {@link CentroEducativoApiDTO}.
     */
    public List<CentroEducativoApiDTO> findCentrosConVisitas() {
        try {
            String query = sqlQueries.getProperty("visita.api.findCentrosConVisitas");
            return jdbcTemplate.query(query, new RowMapper<CentroEducativoApiDTO>() {
                @Override
                public CentroEducativoApiDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                    CentroEducativoApiDTO dto = new CentroEducativoApiDTO();
                    dto.setCodigo(rs.getString("codigo"));
                    dto.setNombre(rs.getString("nombre"));
                    dto.setDireccion(rs.getString("direccion"));
                    dto.setProfesorNombre(rs.getString("profesorNombre"));
                    dto.setProfesorApellidos(rs.getString("profesorApellidos"));
                    dto.setProfesorEmail(rs.getString("profesorEmail"));
                    return dto;
                }
            });
        } catch (DataAccessException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Inserta un nuevo centro educativo en la base de datos.
     *
     * @param centro Objeto {@link CentroEducativoApiDTO} con los datos del centro a registrar.
     * @return {@code true} si la inserción fue correcta; {@code false} si ocurrió un error.
     */
    public boolean addCentroEducativo(CentroEducativoApiDTO centro) {
        try {
            String query = sqlQueries.getProperty("centro.insert");
            int rows = jdbcTemplate.update(query,
                    centro.getCodigo(),
                    centro.getNombre(),
                    centro.getDireccion(),
                    centro.getProfesorNombre(),
                    centro.getProfesorApellidos(),
                    centro.getProfesorEmail());
            return rows > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Registra de forma atómica una nueva solicitud de visita en estado PENDIENTE
     * junto con sus días preferibles, sin asociarle ningún monitor.
     *
     * @param solicitud        Datos de la solicitud de visita a crear.
     * @param diasNormalizados Lista validada de días de la semana preferibles.
     * @return La {@link SolicitudVisitaApiDTO} creada con su ID generado, o {@code null} si falla.
     */
    @Transactional
    public SolicitudVisitaApiDTO addSolicitudSinMonitor(SolicitudVisitaApiDTO solicitud, List<String> diasNormalizados) {
        try {
            String sqlInsertSolicitud = sqlQueries.getProperty("solicitud.insert");
            String sqlInsertDia = sqlQueries.getProperty("solicitud.insertDia");

            KeyHolder keyHolder = new GeneratedKeyHolder();
            int rows = jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sqlInsertSolicitud, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, solicitud.getCodigoCentro());
                ps.setInt(2, solicitud.getNumeroEstudiantes());
                ps.setString(3, solicitud.getNivelEducativo());
                return ps;
            }, keyHolder);

            if (rows > 0 && keyHolder.getKey() != null) {
                Long solicitudId = keyHolder.getKey().longValue();
                solicitud.setId(solicitudId);
                solicitud.setEstado("PENDIENTE");
                solicitud.setDiasPreferibles(diasNormalizados);
                solicitud.setMonitorId(null);
                solicitud.setNombreMonitor(null);
                solicitud.setDiaAsignado(null);

                for (String dia : diasNormalizados) {
                    jdbcTemplate.update(sqlInsertDia, solicitudId, dia);
                }
                return solicitud;
            }
            return null;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Busca una solicitud de visita por su identificador único, cargando también
     * sus días preferibles y los datos del monitor si está asignada.
     *
     * @param solicitudId Identificador de la solicitud de visita.
     * @return Objeto {@link SolicitudVisitaApiDTO} encontrado, o {@code null} si no existe.
     */
    public SolicitudVisitaApiDTO findSolicitudById(Long solicitudId) {
        try {
            String query = sqlQueries.getProperty("visita.api.findSolicitudById");
            String queryDias = sqlQueries.getProperty("solicitud.findDiasBySolicitud");

            List<SolicitudVisitaApiDTO> resultados = jdbcTemplate.query(query, new RowMapper<SolicitudVisitaApiDTO>() {
                @Override
                public SolicitudVisitaApiDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                    SolicitudVisitaApiDTO dto = new SolicitudVisitaApiDTO();
                    dto.setId(rs.getLong("id"));
                    dto.setCodigoCentro(rs.getString("codigoCentro"));
                    dto.setNombreCentro(rs.getString("nombreCentro"));
                    dto.setNumeroEstudiantes(rs.getInt("numeroEstudiantes"));
                    dto.setNivelEducativo(rs.getString("nivelEducativo"));
                    dto.setEstado(rs.getString("estado"));
                    long monitorId = rs.getLong("monitorId");
                    dto.setMonitorId(rs.wasNull() ? null : monitorId);
                    dto.setNombreMonitor(rs.getString("nombreMonitor"));
                    dto.setDiaAsignado(rs.getString("diaAsignado"));
                    return dto;
                }
            }, solicitudId);

            if (resultados.isEmpty()) {
                return null;
            }

            SolicitudVisitaApiDTO solicitud = resultados.get(0);
            List<String> dias = jdbcTemplate.queryForList(queryDias, String.class, solicitud.getId());
            solicitud.setDiasPreferibles(dias);
            return solicitud;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Actualiza el número de estudiantes y/o el nivel educativo de una solicitud existente.
     *
     * @param solicitudId       Identificador de la solicitud a modificar.
     * @param numeroEstudiantes Nuevo número de estudiantes.
     * @param nivelEducativo    Nuevo nivel educativo.
     * @return {@code true} si se actualizó el registro; {@code false} en caso contrario.
     */
    public boolean updateSolicitudCaracteristicas(Long solicitudId, Integer numeroEstudiantes, String nivelEducativo) {
        try {
            String query = sqlQueries.getProperty("visita.api.updateSolicitudCaracteristicas");
            int rows = jdbcTemplate.update(query, numeroEstudiantes, nivelEducativo, solicitudId);
            return rows > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Reemplaza de forma atómica los días preferibles asociados a una solicitud de visita.
     *
     * @param solicitudId      Identificador de la solicitud de visita.
     * @param diasNormalizados Lista validada de días (al menos un día).
     * @return {@code true} si la actualización se completó correctamente; {@code false} si falla.
     */
    @Transactional
    public boolean updateDiasPreferibles(Long solicitudId, List<String> diasNormalizados) {
        try {
            String sqlDelete = sqlQueries.getProperty("visita.api.deleteDiasBySolicitud");
            String sqlInsert = sqlQueries.getProperty("solicitud.insertDia");

            jdbcTemplate.update(sqlDelete, solicitudId);
            for (String dia : diasNormalizados) {
                jdbcTemplate.update(sqlInsert, solicitudId, dia);
            }
            return true;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Recupera los datos completos de una visita asignada por su identificador.
     *
     * @param visitaId Identificador en la tabla {@code visitas_asignadas}.
     * @return Objeto {@link VisitaAsignadaApiDTO} encontrado, o {@code null} si no existe.
     */
    public VisitaAsignadaApiDTO findVisitaAsignadaById(Long visitaId) {
        try {
            String query = sqlQueries.getProperty("visita.api.findVisitaAsignadaById");
            List<VisitaAsignadaApiDTO> resultados = jdbcTemplate.query(query, new RowMapper<VisitaAsignadaApiDTO>() {
                @Override
                public VisitaAsignadaApiDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                    VisitaAsignadaApiDTO dto = new VisitaAsignadaApiDTO();
                    dto.setId(rs.getLong("id"));
                    dto.setSolicitudId(rs.getLong("solicitudId"));
                    dto.setCodigoCentro(rs.getString("codigoCentro"));
                    dto.setNombreCentro(rs.getString("nombreCentro"));
                    dto.setNumeroEstudiantes(rs.getInt("numeroEstudiantes"));
                    dto.setNivelEducativo(rs.getString("nivelEducativo"));
                    dto.setMonitorId(rs.getLong("monitorId"));
                    dto.setNombreMonitor(rs.getString("nombreMonitor"));
                    dto.setDiaAsignado(rs.getString("diaAsignado"));
                    dto.setEstado(rs.getString("estado"));
                    return dto;
                }
            }, visitaId);

            return resultados.isEmpty() ? null : resultados.get(0);
        } catch (DataAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Comprueba si un monitor tiene disponibilidad registrada para un día de la semana.
     *
     * @param monitorId Identificador del monitor.
     * @param dia       Día de la semana (LUNES a VIERNES).
     * @return {@code true} si el monitor trabaja ese día; {@code false} en caso contrario.
     */
    public boolean tieneMonitorDisponibilidadEnDia(Long monitorId, String dia) {
        try {
            String query = sqlQueries.getProperty("visita.api.checkMonitorDisponibleDia");
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, monitorId, dia);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Comprueba si un monitor ya tiene otra visita activa asignada ese mismo día.
     *
     * @param monitorId       Identificador del monitor candidato.
     * @param dia             Día asignado de la visita.
     * @param visitaIdExcluir Identificador de la visita que se está reasignando.
     * @return {@code true} si el monitor ya está ocupado ese día; {@code false} si está libre.
     */
    public boolean estaMonitorOcupadoEnDia(Long monitorId, String dia, Long visitaIdExcluir) {
        try {
            String query = sqlQueries.getProperty("visita.api.checkMonitorOcupadoDia");
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, monitorId, dia, visitaIdExcluir);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return true;
        }
    }

    /**
     * Reasigna el monitor responsable de una visita escolar activa.
     *
     * @param visitaId       Identificador de la visita asignada.
     * @param nuevoMonitorId Identificador del nuevo monitor.
     * @return {@code true} si se actualizó correctamente; {@code false} en caso contrario.
     */
    public boolean updateMonitorVisita(Long visitaId, Long nuevoMonitorId) {
        try {
            String query = sqlQueries.getProperty("visita.api.updateMonitorVisita");
            int rows = jdbcTemplate.update(query, nuevoMonitorId, visitaId);
            return rows > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Comprueba si una solicitud tiene alguna visita activa con monitor asignado.
     *
     * @param solicitudId Identificador de la solicitud.
     * @return {@code true} si tiene monitor asignado; {@code false} en caso contrario.
     */
    public boolean tieneSolicitudMonitorAsignado(Long solicitudId) {
        try {
            String query = sqlQueries.getProperty("visita.api.countVisitasAsignadasBySolicitud");
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, solicitudId);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return true;
        }
    }

    /**
     * Realiza el borrado físico de una solicitud de visita sin monitor y de sus días preferibles.
     *
     * @param solicitudId Identificador de la solicitud a eliminar.
     * @return {@code true} si se eliminó correctamente; {@code false} en caso contrario.
     */
    @Transactional
    public boolean deleteSolicitudSinMonitor(Long solicitudId) {
        try {
            String sqlDeleteDias = sqlQueries.getProperty("visita.api.deleteDiasBySolicitud");
            String sqlDeleteSolicitud = sqlQueries.getProperty("visita.api.deleteSolicitudById");

            jdbcTemplate.update(sqlDeleteDias, solicitudId);
            int rows = jdbcTemplate.update(sqlDeleteSolicitud, solicitudId);
            return rows > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }
}
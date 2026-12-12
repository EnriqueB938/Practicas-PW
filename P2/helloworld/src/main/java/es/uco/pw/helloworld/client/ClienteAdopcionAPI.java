package es.uco.pw.helloworld.client;

import java.util.Arrays;
import java.util.List;
import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.helloworld.model.domain.AdopcionDTO;
import es.uco.pw.helloworld.model.domain.FallecimientoDTO;

/**
 * Cliente de prueba para la API REST de adopciones.
 */
public class ClienteAdopcionAPI
{
    private static final String BASE_URL = "http://localhost:8080/api/adopciones";

    /**
     * Ejecuta las pruebas de GET, POST y PATCH.
     * @param args argumentos de ejecucion.
     */
    public static void main(String[] args)
    {
        RestTemplate rest = new RestTemplate();

        sendGetRequests(rest);
        sendPostRequests(rest);
        sendPatchRequests();
    }

    /**
     * Prueba las cuatro consultas GET de adopciones.
     * @param rest cliente HTTP utilizado para las peticiones.
     */
    private static void sendGetRequests(RestTemplate rest)
    {
        sendGetRequest(rest, "ADOPCIONES POSTERIORES A UNA FECHA",
                BASE_URL + "?fecha=1900-01-01");

        sendGetRequest(rest, "ADOPCIONES ACTIVAS DE UNA PERSONA",
                BASE_URL + "/persona/99999999Z/activas");

        sendGetRequest(rest, "ADOPCIONES FINALIZADAS POR FALLECIMIENTO",
                BASE_URL + "/persona/99999999Z/fallecimientos");

        sendGetRequest(rest, "ADOPCIONES DE UN ADMINISTRATIVO",
                BASE_URL + "/administrativo/1");
    }

    /**
     * Realiza una consulta GET y muestra las adopciones recibidas.
     * @param rest cliente HTTP.
     * @param description descripcion de la peticion.
     * @param url direccion del endpoint.
     */
    private static void sendGetRequest(RestTemplate rest, String description, String url)
    {
        System.out.println("\n==== GET: " + description + " ====");

        try
        {
            ResponseEntity<AdopcionDTO[]> response =
                    rest.getForEntity(url, AdopcionDTO[].class);

            List<AdopcionDTO> adopciones = Arrays.asList(response.getBody());

            System.out.println("HTTP: " + response.getStatusCode());

            if (adopciones.isEmpty())
            {
                System.out.println("No se han encontrado adopciones.");
            }

            for (AdopcionDTO adopcion : adopciones)
            {
                System.out.println("Fecha: " + adopcion.getFecha());
                System.out.println("Adoptante: " + adopcion.getNombre()
                        + " " + adopcion.getApellidos());
                System.out.println("DNI: " + adopcion.getDniAdoptante());
                System.out.println("Animal: " + adopcion.getNombreAnimal());
                System.out.println("Codigo: " + adopcion.getCodigoAnimal());
                System.out.println("Estado: " + adopcion.getEstado());
                System.out.println("--------------------------");
            }
        }
        catch (RestClientException exception)
        {
            System.out.println("Error GET: " + exception.getMessage());
        }
    }

    /**
     * Prueba las validaciones del POST con peticiones incorrectas.
     * @param rest cliente HTTP.
     */
    private static void sendPostRequests(RestTemplate rest)
    {
        System.out.println("\n==== POST: ADOPCION CON DATOS INCOMPLETOS ====");

        AdopcionDTO adopcionInvalida = new AdopcionDTO();

        try
        {
            rest.postForEntity(BASE_URL + "?administrativoId=1",
                    adopcionInvalida, AdopcionDTO.class);
        }
        catch (HttpClientErrorException exception)
        {
            System.out.println("HTTP: " + exception.getStatusCode());
            System.out.println("Peticion rechazada correctamente.");
        }

        System.out.println("\n==== POST: ADMINISTRATIVO INEXISTENTE ====");

        AdopcionDTO adopcion = new AdopcionDTO();
        adopcion.setDniAdoptante("PRUEBA-NO-INSERTAR");
        adopcion.setNombre("Prueba");
        adopcion.setApellidos("API");
        adopcion.setDireccion("Direccion de prueba");
        adopcion.setFechaNacimiento(LocalDate.of(1995, 1, 1));
        adopcion.setTelefono("600000000");
        adopcion.setCodigoAnimal("ANIMAL-INEXISTENTE");

        try
        {
            rest.postForEntity(
                    BASE_URL + "?administrativoId={id}",
                    adopcion,
                    AdopcionDTO.class,
                    Long.MAX_VALUE);
        }
        catch (HttpClientErrorException exception)
        {
            System.out.println("HTTP: " + exception.getStatusCode());
            System.out.println("Peticion rechazada correctamente.");
        }
    }

    /**
     * Prueba el PATCH de fallecimiento con peticiones incorrectas.
     */
    private static void sendPatchRequests()
    {
        RestTemplate rest = new RestTemplate(
                new HttpComponentsClientHttpRequestFactory());

        System.out.println("\n==== PATCH: ANIMAL INEXISTENTE ====");

        FallecimientoDTO fallecimiento = new FallecimientoDTO();
        fallecimiento.setCodigoAnimal("ANIMAL-INEXISTENTE-PRUEBA");
        fallecimiento.setFechaFallecimiento(LocalDate.of(2026, 12, 1));

        try
        {
            rest.patchForObject(
                    BASE_URL + "/fallecimiento",
                    fallecimiento,
                    FallecimientoDTO.class);

            System.out.println("Peticion procesada.");
        }
        catch (HttpClientErrorException exception)
        {
            System.out.println("HTTP: " + exception.getStatusCode());
            System.out.println("Peticion rechazada correctamente.");
        }
        catch (RestClientException exception)
        {
            System.out.println("Error PATCH: " + exception.getMessage());
        }

        System.out.println("\n==== PATCH: FECHA DE FALLECIMIENTO FUTURA ====");

        fallecimiento.setFechaFallecimiento(LocalDate.of(2027, 1, 1));

        try
        {
            rest.patchForObject(
                    BASE_URL + "/fallecimiento",
                    fallecimiento,
                    FallecimientoDTO.class);
        }
        catch (HttpClientErrorException exception)
        {
            System.out.println("HTTP: " + exception.getStatusCode());
            System.out.println("Fecha futura rechazada correctamente.");
        }
    }
}
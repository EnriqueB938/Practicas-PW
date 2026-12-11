package es.uco.pw.helloworld.client;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.model.domain.HistorialClinicoDTO;
import es.uco.pw.helloworld.model.domain.IngresoDTO;
import es.uco.pw.helloworld.model.domain.IngresoHospital;
import es.uco.pw.helloworld.model.domain.RecintoDTO;

/**
 * Cliente Java de pruebas para invocar los endpoints GET y POST de la API de Animales y Recintos
 */
public class ClienteAnimalAPI 
{
    private static final String BASE_URL = "http://localhost:8080/api";
    public static void main(String[] args) 
    {
        sendGetRequests();
        sendPostRequests();
    }

    private static void sendGetRequests() 
    {
        RestTemplate rest = new RestTemplate();

        System.out.println("==== 1. GET animales en el refugio ====");
        ResponseEntity<AnimalDTO[]> respAnimales = rest.getForEntity(BASE_URL + "/animales", AnimalDTO[].class);
        List<AnimalDTO> lista = Arrays.asList(respAnimales.getBody());
        lista.forEach(a -> System.out.println(a.getCodigoRegistro() + " - " + a.getNombre()));

        System.out.println("\n==== 2. GET animales por recinto (id=1) ====");
        ResponseEntity<AnimalDTO[]> respRecinto = rest.getForEntity(BASE_URL + "/animales?recintoId=1", AnimalDTO[].class);
        Arrays.asList(respRecinto.getBody()).forEach(a -> System.out.println(a.getCodigoRegistro() + " - " + a.getNombre()));

        System.out.println("\n==== 3. GET animales en el hospital ====");
        ResponseEntity<IngresoHospital[]> respHosp = rest.getForEntity(BASE_URL + "/animales/hospital", IngresoHospital[].class);
        Arrays.asList(respHosp.getBody()).forEach(h -> System.out.println(h.getNombreAnimal() + " (" + h.getDiasIngresado() + " días)"));

        System.out.println("\n==== 4. GET animales por veterinario (id=1) ====");
        ResponseEntity<AnimalDTO[]> respVet = rest.getForEntity(BASE_URL + "/animales?veterinarioId=1", AnimalDTO[].class);
        Arrays.asList(respVet.getBody()).forEach(a -> System.out.println(a.getCodigoRegistro() + " - " + a.getNombre()));

        System.out.println("\n==== 5. GET historial clínico (válido) ====");
        HistorialClinicoDTO historial = rest.getForObject(BASE_URL + "/animales/{codigo}/historial", HistorialClinicoDTO.class, "PER-00000000003");
        System.out.println("Animal: " + historial.getCodigoAnimal() + " | Vet: " + historial.getVeterinario() + " | Ingresos: " + historial.getIngresos().size());

        System.out.println("\n==== 6. GET historial clínico (error 404 - no existe) ====");
        try 
        {
            rest.getForObject(BASE_URL + "/animales/{codigo}/historial", HistorialClinicoDTO.class, "NO-EXISTE");
        } 
        catch (HttpClientErrorException e) 
        {
            System.out.println("Error esperado: " + e.getStatusCode());
        }
    }

    private static void sendPostRequests() 
    {
        RestTemplate rest = new RestTemplate();

        System.out.println("\n==== 7. POST nuevo animal sin recinto (válido) ====");
        AnimalDTO nuevoAnimal = new AnimalDTO("PER-API-000001", "Perro", "Beagle", "Toby", 2, "SANO", null, null);
        try 
        {
            ResponseEntity<AnimalDTO> resp = rest.postForEntity(BASE_URL + "/animales", nuevoAnimal, AnimalDTO.class);
            System.out.println("Status: " + resp.getStatusCode() + " | Creado: " + resp.getBody().getNombre());
        } 
        catch (HttpClientErrorException e) 
        {
            System.out.println("Error: " + e.getStatusCode());
        }

        System.out.println("\n==== 8. POST animal duplicado (error 422) ====");
        try 
        {
            rest.postForEntity(BASE_URL + "/animales", nuevoAnimal, AnimalDTO.class);
        } 
        catch (HttpClientErrorException e) 
        {
            System.out.println("Error esperado: " + e.getStatusCode());
        }

        System.out.println("\n==== 9. POST nuevo recinto (válido) ====");
        RecintoDTO nuevoRecinto = new RecintoDTO(null, "Zona Aves C", "Sector Este", 15, 0);
        try 
        {
            ResponseEntity<RecintoDTO> resp = rest.postForEntity(BASE_URL + "/recintos", nuevoRecinto, RecintoDTO.class);
            System.out.println("Status: " + resp.getStatusCode() + " | Recinto: " + resp.getBody().getNombre());
        } 
        catch (HttpClientErrorException e) 
        {
            System.out.println("Error: " + e.getStatusCode());
        }

        System.out.println("\n==== 10. POST recinto inválido (capacidad 0 -> error 422) ====");
        RecintoDTO recintoInvalido = new RecintoDTO(null, "Recinto Malo", "Sector X", 0, 0);
        try 
        {
            rest.postForEntity(BASE_URL + "/recintos", recintoInvalido, RecintoDTO.class);
        } 
        catch (HttpClientErrorException e) 
        {
            System.out.println("Error esperado: " + e.getStatusCode());
        }

        System.out.println("\n==== 11. POST nuevo ingreso hospitalario (válido) ====");
        IngresoDTO nuevoIngreso = new IngresoDTO();
        nuevoIngreso.setFechaIngreso(LocalDate.now());
        nuevoIngreso.setVeterinarioId(1L);
        nuevoIngreso.setMedicacion("Antiinflamatorio 20mg");
        try 
        {
            ResponseEntity<IngresoDTO> resp = rest.postForEntity(BASE_URL + "/animales/{codigo}/ingresos", nuevoIngreso, IngresoDTO.class, "PER-API-000001");
            System.out.println("Status: " + resp.getStatusCode() + " | Medicación: " + resp.getBody().getMedicacion());
        } 
        catch (HttpClientErrorException e) 
        {
            System.out.println("Error: " + e.getStatusCode());
        }
    }
}
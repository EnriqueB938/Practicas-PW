package es.uco.pw.helloworld.client;

import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.model.domain.IngresoDTO;
import es.uco.pw.helloworld.model.domain.RecintoDTO;
import es.uco.pw.helloworld.model.domain.VeterinarioDTO;

/**
 * Cliente Java de pruebas para invocar los endpoints PUT y PATCH de la API de Animales
 */
public class ClienteAnimalAPI2 
{
    private static final String BASE_URL = "http://localhost:8080/api/animales";
    public static void main(String[] args) 
    {
        sendPutRequests();
        sendPatchRequests();
    }

    private static void sendPutRequests() 
    {
        RestTemplate rest = new RestTemplate();

        System.out.println("==== 1. PUT tratamiento vigente (válido - Rocky está hospitalizado) ====");
        try 
        {
            IngresoDTO tratamiento = new IngresoDTO();
            tratamiento.setMedicacion("Antibiótico reforzado 100mg/día");
            rest.put(BASE_URL + "/{codigo}/tratamiento", tratamiento, "PER-00000000003");
            System.out.println("Tratamiento reemplazado correctamente.");
        } 
        catch (RestClientException e) 
        {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n==== 2. PUT tratamiento (error 422 - Luna no está hospitalizada) ====");
        try 
        {
            IngresoDTO tratamiento = new IngresoDTO();
            tratamiento.setMedicacion("Vitaminas");
            rest.put(BASE_URL + "/{codigo}/tratamiento", tratamiento, "GAT-00000000002");
        } 
        catch (RestClientException e) 
        {
            System.out.println("Error esperado: " + e.getMessage());
        }
    }

    private static void sendPatchRequests() 
    {
        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

        System.out.println("\n==== 3. PATCH información de animal (válido) ====");
        try 
        {
            AnimalDTO cambios = new AnimalDTO();
            cambios.setNombre("Maximus");
            cambios.setEdad(4);
            AnimalDTO resp = rest.patchForObject(BASE_URL + "/{codigo}", cambios, AnimalDTO.class, "PER-00000000001");
            System.out.println("Actualizado: " + resp.getNombre() + " (" + resp.getEdad() + " años)");
        } 
        catch (RestClientException e) 
        {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n==== 4. PATCH veterinario asignado (válido - vet id=1) ====");
        try 
        {
            VeterinarioDTO vet = new VeterinarioDTO();
            vet.setId(1L);
            VeterinarioDTO resp = rest.patchForObject(BASE_URL + "/{codigo}/veterinario", vet, VeterinarioDTO.class, "PER-00000000001");
            System.out.println("Veterinario asignado ID: " + resp.getId());
        } 
        catch (RestClientException e) 
        {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n==== 5. PATCH veterinario inexistente (error 422) ====");
        try 
        {
            VeterinarioDTO vetInvalido = new VeterinarioDTO();
            vetInvalido.setId(999L);
            rest.patchForObject(BASE_URL + "/{codigo}/veterinario", vetInvalido, VeterinarioDTO.class, "PER-00000000001");
        } 
        catch (RestClientException e) 
        {
            System.out.println("Error esperado: " + e.getMessage());
        }

        System.out.println("\n==== 6. PATCH cambiar de recinto (válido - Luna a recinto 1) ====");
        try 
        {
            RecintoDTO destino = new RecintoDTO();
            destino.setId(1L);
            AnimalDTO resp = rest.patchForObject(BASE_URL + "/{codigo}/recinto", destino, AnimalDTO.class, "GAT-00000000002");
            System.out.println("Luna movida al recinto ID: " + resp.getRecintoId());
        } 
        catch (RestClientException e) 
        {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n==== 7. PATCH mover al hospital (error 422 - hospital prohibido) ====");
        try 
        {
            RecintoDTO hospital = new RecintoDTO();
            hospital.setId(3L);
            rest.patchForObject(BASE_URL + "/{codigo}/recinto", hospital, AnimalDTO.class, "GAT-00000000002");
        } 
        catch (RestClientException e) 
        {
            System.out.println("Error esperado: " + e.getMessage());
        }
    }
}
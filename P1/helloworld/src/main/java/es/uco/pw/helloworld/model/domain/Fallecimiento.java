package es.uco.pw.helloworld.model.domain;

public class Fallecimiento {
    private String codigoAnimal;
    private String fechaFallecimiento;

    public Fallecimiento(){
        
    }

    public Fallecimiento(String codigoAnimal, String fechaFallecimiento) {
        this.codigoAnimal = codigoAnimal;
        this.fechaFallecimiento = fechaFallecimiento;
    }

    public String getCodigoAnimal() {
        return codigoAnimal;
    }

    public void setCodigoAnimal(String codigoAnimal) {
        this.codigoAnimal = codigoAnimal;
    }

    public String getFechaFallecimiento() {
        return fechaFallecimiento;
    }

    public void setFechaFallecimiento(String fechaFallecimiento) {
        this.fechaFallecimiento = fechaFallecimiento;
    }


}

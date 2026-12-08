package cl.duoc.espaciodeportivo.model;

public class Usuario {
    private String rut;
    private String nombre;
    private String telefono;
    private String perfil;

    public Usuario() {
    }

    public Usuario(String rut, String nombre, String telefono, String perfil) {
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
        this.perfil = perfil;
    }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }

    @Override
    public String toString() {
        return nombre + " (" + rut + " - " + perfil + ")";
    }
}

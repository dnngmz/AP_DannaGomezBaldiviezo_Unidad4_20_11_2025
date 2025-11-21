package com.example.ep_dannagomezbaldiviezo_unidad4_20_11_2025;

public class Empresa {
    public int IdEmpresa;
    public String Nombre;
    public String Telefono;
    public String Domicilio;
    public String Observaciones;
    public String Contacto;
    public String Abreviatura;

    public Empresa() {
    }

    public Empresa(int idEmpresa, String nombre, String telefono, String domicilio, String observaciones, String contacto, String abreviatura) {
        IdEmpresa = idEmpresa;
        Nombre = nombre;
        Telefono = telefono;
        Domicilio = domicilio;
        Observaciones = observaciones;
        Contacto = contacto;
        Abreviatura = abreviatura;
    }

    public int getIdEmpresa() {
        return IdEmpresa;
    }

    public void setIdEmpresa(int idEmpresa) {
        IdEmpresa = idEmpresa;
    }

    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String nombre) {
        Nombre = nombre;
    }

    public String getTelefono() {
        return Telefono;
    }

    public void setTelefono(String telefono) {
        Telefono = telefono;
    }

    public String getDomicilio() {
        return Domicilio;
    }

    public void setDomicilio(String domicilio) {
        Domicilio = domicilio;
    }

    public String getObservaciones() {
        return Observaciones;
    }

    public void setObservaciones(String observaciones) {
        Observaciones = observaciones;
    }

    public String getContacto() {
        return Contacto;
    }

    public void setContacto(String contacto) {
        Contacto = contacto;
    }

    public String getAbreviatura() {
        return Abreviatura;
    }

    public void setAbreviatura(String abreviatura) {
        Abreviatura = abreviatura;
    }
}

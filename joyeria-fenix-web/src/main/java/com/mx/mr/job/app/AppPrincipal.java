package com.mx.mr.job.app;

import javax.ejb.EJB;
import javax.ws.rs.ApplicationPath;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Application;
import javax.ws.rs.core.MediaType;

import com.mx.mr.job.controller.CalculadoraPrecios; // Importación del módulo core

@ApplicationPath("api")
@Path("/cliente")
public class AppPrincipal extends Application{
	
	@EJB // Inyección del EJB del módulo 'business'
    private CalculadoraPrecios servicio;
	
	@GET
    @Path("/saludo")
    @Produces(MediaType.TEXT_PLAIN)
    public String saludar(@QueryParam("nombre") String nombre) {
        // Usamos la lógica de negocio inyectada
        return servicio.obtenerMensaje(nombre);
    }
	
    public static void main(String[] args) {
        double precioAnillo = 1500.00;
        
        // Usamos la lógica del módulo 'core'
        double iva = CalculadoraPrecios.calcularIVA(precioAnillo);
        double total = CalculadoraPrecios.calcularPrecioTotal(precioAnillo);

        System.out.println("--- Joyería Fénix App ---");
        System.out.println("Precio Base del Anillo: $" + precioAnillo);
        System.out.println("IVA (16%):              $" + iva);
        System.out.println("Precio Total a Pagar:   $" + total);
    }
}

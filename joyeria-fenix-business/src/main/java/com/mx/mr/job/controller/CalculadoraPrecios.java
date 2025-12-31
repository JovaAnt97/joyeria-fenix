package com.mx.mr.job.controller;

import java.io.Serializable;

import javax.ejb.Stateless;

@Stateless
public class CalculadoraPrecios implements Serializable{
	public static double calcularIVA(double precioBase) {
        // Suponiendo un IVA del 16% para el ejemplo
        return precioBase * 0.16;
    }

    public static double calcularPrecioTotal(double precioBase) {
        return precioBase + calcularIVA(precioBase);
    }

	public String obtenerMensaje(String nombre) {
		// TODO Auto-generated method stub
		return null;
	}

}

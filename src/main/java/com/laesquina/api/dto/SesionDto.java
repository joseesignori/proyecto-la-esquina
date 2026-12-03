package com.laesquina.api.dto;

/** Datos de la sesión iniciada: quién es el usuario y qué rol tiene. */
public record SesionDto(String usuario, String nombreCompleto, String rol, String etiquetaRol) {
}

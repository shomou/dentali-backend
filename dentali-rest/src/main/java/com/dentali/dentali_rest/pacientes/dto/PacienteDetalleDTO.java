package com.dentali.dentali_rest.pacientes.dto;

/**
 * Detalle de un paciente. Solo puede ser una de estas dos vistas:
 * - PacienteResponseDTO: completo (DOCTOR)
 * - PacienteAdministrativoDTO: sin datos sensibles (RECEPCION, ADMIN sin doctor)
 */
public sealed interface PacienteDetalleDTO
        permits PacienteResponseDTO, PacienteAdministrativoDTO {

    Long id();
}
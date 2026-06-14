package com.example.nutriScan.Clinico.mappers;

import org.springframework.stereotype.Component;

import com.example.nutriScan.Clinico.dto.historial.HistorialClinicoItem;
import com.example.nutriScan.Clinico.entity.ClienteEnfermedad;
import com.example.nutriScan.Clinico.entity.Enfermedad;

@Component
public class HistorialClinicoMapper {

    /**
     * Construye un ítem del checklist. Si `relacion` es null, la enfermedad no la
     * padece el cliente (casilla desmarcada).
     */
    public HistorialClinicoItem toItem(Enfermedad enfermedad, ClienteEnfermedad relacion) {
        return HistorialClinicoItem.builder()
                .idEnfermedad(enfermedad.getIdEnfermedad())
                .nombre(enfermedad.getNombre())
                .descripcion(enfermedad.getDescripcion())
                .nivelRiesgo(enfermedad.getNivelRiesgo())
                .padece(relacion != null)
                .idClienteEnfermedad(relacion != null ? relacion.getIdClienteEnfermedad() : null)
                .fechaDiagnostico(relacion != null ? relacion.getFechaDiagnostico() : null)
                .observaciones(relacion != null ? relacion.getObservaciones() : null)
                .build();
    }
}

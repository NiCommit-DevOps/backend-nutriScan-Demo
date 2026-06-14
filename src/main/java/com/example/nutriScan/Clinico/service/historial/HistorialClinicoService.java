package com.example.nutriScan.Clinico.service.historial;

import java.util.List;

import com.example.nutriScan.Clinico.dto.historial.DetalleDiagnosticoUpdate;
import com.example.nutriScan.Clinico.dto.historial.HistorialClinicoItem;

public interface HistorialClinicoService {

    /** Checklist completo: todas las enfermedades, marcando las que padece el cliente. */
    List<HistorialClinicoItem> obtenerChecklist(Long idUsuario);

    /** Sincroniza el historial con la lista de enfermedades marcadas (inserta/elimina el diff). */
    List<HistorialClinicoItem> actualizar(Long idUsuario, List<Long> idsEnfermedades);

    /** Edita fecha de diagnóstico y observaciones de una enfermedad ya vinculada. */
    HistorialClinicoItem actualizarDetalle(Long idUsuario, Long idEnfermedad, DetalleDiagnosticoUpdate dto);
}

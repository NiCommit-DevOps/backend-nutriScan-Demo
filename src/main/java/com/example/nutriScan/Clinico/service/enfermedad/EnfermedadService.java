package com.example.nutriScan.Clinico.service.enfermedad;

import java.util.List;

import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadCreate;
import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadResponse;
import com.example.nutriScan.Clinico.dto.enfermedad.EnfermedadUpdate;

public interface EnfermedadService {

    EnfermedadResponse crear(EnfermedadCreate dto);

    EnfermedadResponse actualizar(Long id, EnfermedadUpdate dto);

    EnfermedadResponse obtenerPorId(Long id);

    List<EnfermedadResponse> listar();

    void eliminar(Long id);
}

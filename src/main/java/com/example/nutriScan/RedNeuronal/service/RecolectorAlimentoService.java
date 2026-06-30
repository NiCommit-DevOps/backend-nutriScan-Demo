package com.example.nutriScan.RedNeuronal.service;

import java.util.List;

import com.example.nutriScan.RedNeuronal.dto.DeteccionRequestDTO;
import com.example.nutriScan.RedNeuronal.dto.HistorialDeteccionDTO;
import com.example.nutriScan.RedNeuronal.dto.RecolectorAlimentoDTO;

public interface RecolectorAlimentoService {

    RecolectorAlimentoDTO recolectarDatos(
            Long idUsuario,
            DeteccionRequestDTO request);

    List<HistorialDeteccionDTO> listarHistorial(Long idUsuario);
}

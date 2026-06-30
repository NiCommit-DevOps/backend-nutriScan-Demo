package com.example.nutriScan.RedNeuronal.service;

import java.util.List;

import com.example.nutriScan.RedNeuronal.dto.RecetaDTO;
import com.example.nutriScan.RedNeuronal.dto.RegistroRecetasDTO;

public interface RegistroRecetasService {

    void guardar(Long idCliente, RecetaDTO receta);

    List<RegistroRecetasDTO> listar(Long idUsuario);

}
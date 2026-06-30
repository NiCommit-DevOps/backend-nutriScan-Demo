package com.example.nutriScan.RedNeuronal.service;

import com.example.nutriScan.RedNeuronal.dto.ChatRequestDTO;
import com.example.nutriScan.RedNeuronal.dto.RespuestaIaDTO;

public interface IaService {

    RespuestaIaDTO responderChat(Long idUsuario, ChatRequestDTO request);
}

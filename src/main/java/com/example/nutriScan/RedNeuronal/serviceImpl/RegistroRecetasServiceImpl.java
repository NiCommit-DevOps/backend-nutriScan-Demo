package com.example.nutriScan.RedNeuronal.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Acceso.repository.ClienteRepository;
import com.example.nutriScan.RedNeuronal.dto.RecetaDTO;
import com.example.nutriScan.RedNeuronal.dto.RegistroRecetasDTO;
import com.example.nutriScan.RedNeuronal.entity.RegistroRecetas;
import com.example.nutriScan.RedNeuronal.repository.RegistroRecetasRepository;
import com.example.nutriScan.RedNeuronal.service.RegistroRecetasService;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegistroRecetasServiceImpl implements RegistroRecetasService {

    private final ClienteRepository clienteRepository;

    private final RegistroRecetasRepository registroRecetasRepository;

    @Override
    @Transactional
    public void guardar(Long idCliente, RecetaDTO receta) {

        if (receta == null) {
        return;
    }

    RegistroRecetas registro = RegistroRecetas.builder()
            .idCliente(idCliente)
            .idReceta(receta.getIdReceta())
            .imagenUrl(receta.getImagenUrl())
            .receta(receta.getInstrucciones())
            .build();

    registroRecetasRepository.save(registro);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroRecetasDTO> listar(Long idUsuario) {

        Cliente cliente = clienteRepository.findByUsuarioIdUsuario(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un perfil de cliente para el usuario autenticado"));

        return registroRecetasRepository.listarPorCliente(cliente.getIdCliente());
    }

}
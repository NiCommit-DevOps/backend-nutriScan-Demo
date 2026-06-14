package com.example.nutriScan.Clinico.service.historial;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Acceso.repository.ClienteRepository;
import com.example.nutriScan.Clinico.dto.historial.DetalleDiagnosticoUpdate;
import com.example.nutriScan.Clinico.dto.historial.HistorialClinicoItem;
import com.example.nutriScan.Clinico.entity.ClienteEnfermedad;
import com.example.nutriScan.Clinico.entity.Enfermedad;
import com.example.nutriScan.Clinico.mappers.HistorialClinicoMapper;
import com.example.nutriScan.Clinico.repository.ClienteEnfermedadRepository;
import com.example.nutriScan.Clinico.repository.EnfermedadRepository;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistorialClinicoServiceImpl implements HistorialClinicoService {

    private final ClienteRepository clienteRepository;
    private final EnfermedadRepository enfermedadRepository;
    private final ClienteEnfermedadRepository clienteEnfermedadRepository;
    private final HistorialClinicoMapper historialMapper;

    @Override
    @Transactional(readOnly = true)
    public List<HistorialClinicoItem> obtenerChecklist(Long idUsuario) {
        Cliente cliente = clienteDe(idUsuario);
        Map<Long, ClienteEnfermedad> relaciones = relacionesPorEnfermedad(cliente.getIdCliente());

        return enfermedadRepository.findAll().stream()
                .map(enf -> historialMapper.toItem(enf, relaciones.get(enf.getIdEnfermedad())))
                .toList();
    }

    @Override
    @Transactional
    public List<HistorialClinicoItem> actualizar(Long idUsuario, List<Long> idsEnfermedades) {
        Cliente cliente = clienteDe(idUsuario);
        Set<Long> marcados = new HashSet<>(idsEnfermedades != null ? idsEnfermedades : List.of());

        Map<Long, ClienteEnfermedad> actuales = relacionesPorEnfermedad(cliente.getIdCliente());

        // Eliminar las que ya no están marcadas
        actuales.keySet().stream()
                .filter(idEnf -> !marcados.contains(idEnf))
                .forEach(idEnf -> clienteEnfermedadRepository
                        .deleteByClienteIdClienteAndEnfermedadIdEnfermedad(cliente.getIdCliente(), idEnf));

        // Insertar las nuevas marcadas (que no existían)
        marcados.stream()
                .filter(idEnf -> !actuales.containsKey(idEnf))
                .forEach(idEnf -> {
                    Enfermedad enfermedad = enfermedadRepository.findById(idEnf)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Enfermedad", idEnf));
                    clienteEnfermedadRepository.save(ClienteEnfermedad.builder()
                            .cliente(cliente)
                            .enfermedad(enfermedad)
                            .fechaDiagnostico(LocalDate.now())
                            .build());
                });

        return obtenerChecklist(idUsuario);
    }

    @Override
    @Transactional
    public HistorialClinicoItem actualizarDetalle(Long idUsuario, Long idEnfermedad, DetalleDiagnosticoUpdate dto) {
        Cliente cliente = clienteDe(idUsuario);
        ClienteEnfermedad relacion = clienteEnfermedadRepository
                .findByClienteIdClienteAndEnfermedadIdEnfermedad(cliente.getIdCliente(), idEnfermedad)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No tienes registrada la enfermedad con id " + idEnfermedad));

        if (dto.fechaDiagnostico() != null) {
            relacion.setFechaDiagnostico(dto.fechaDiagnostico());
        }
        relacion.setObservaciones(dto.observaciones());
        relacion = clienteEnfermedadRepository.save(relacion);

        return historialMapper.toItem(relacion.getEnfermedad(), relacion);
    }

    /* ---------- Helpers ---------- */

    private Cliente clienteDe(Long idUsuario) {
        return clienteRepository.findByUsuarioIdUsuario(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El usuario autenticado no tiene un perfil de cliente asociado"));
    }

    private Map<Long, ClienteEnfermedad> relacionesPorEnfermedad(Long idCliente) {
        return clienteEnfermedadRepository.findByClienteIdCliente(idCliente).stream()
                .collect(Collectors.toMap(ce -> ce.getEnfermedad().getIdEnfermedad(), Function.identity()));
    }
}

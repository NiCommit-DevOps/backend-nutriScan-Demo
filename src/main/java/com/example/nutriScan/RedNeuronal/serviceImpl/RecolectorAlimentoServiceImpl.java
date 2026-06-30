package com.example.nutriScan.RedNeuronal.serviceImpl;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Acceso.repository.ClienteRepository;
import com.example.nutriScan.Clinico.entity.ClienteEnfermedad;
import com.example.nutriScan.Clinico.repository.ClienteEnfermedadRepository;
import com.example.nutriScan.Producto.entity.EnfermedadProducto;
import com.example.nutriScan.Producto.entity.Producto;
import com.example.nutriScan.Producto.repository.EnfermedadProductoRepository;
import com.example.nutriScan.Producto.repository.ImagenProductoRepository;
import com.example.nutriScan.Producto.repository.ProductoRepository;
import com.example.nutriScan.RedNeuronal.dto.CompatibilidadSaludDTO;
import com.example.nutriScan.RedNeuronal.dto.DeteccionRequestDTO;
import com.example.nutriScan.RedNeuronal.dto.HistorialDeteccionDTO;
import com.example.nutriScan.RedNeuronal.dto.RecetaDTO;
import com.example.nutriScan.RedNeuronal.dto.RecolectorAlimentoDTO;
import com.example.nutriScan.RedNeuronal.entity.HistorialDeteccion;
import com.example.nutriScan.RedNeuronal.mappers.HistorialDeteccionMapper;
import com.example.nutriScan.RedNeuronal.mappers.ProductoDeteccionMapper;
import com.example.nutriScan.RedNeuronal.mappers.RecetaMapper;
import com.example.nutriScan.RedNeuronal.repository.HistorialDeteccionRepository;
import com.example.nutriScan.RedNeuronal.repository.RecetaRepository;
import com.example.nutriScan.RedNeuronal.service.RecolectorAlimentoService;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecolectorAlimentoServiceImpl implements RecolectorAlimentoService {

    private final ProductoRepository productoRepository;
    private final ImagenProductoRepository imagenProductoRepository;
    private final ClienteRepository clienteRepository;
    private final ClienteEnfermedadRepository clienteEnfermedadRepository;
    private final EnfermedadProductoRepository enfermedadProductoRepository;
    private final RecetaRepository recetaRepository;
    private final HistorialDeteccionRepository historialRepository;
    private final ProductoDeteccionMapper productoMapper;
    private final RecetaMapper recetaMapper;
    private final HistorialDeteccionMapper historialMapper;

  @Override
@Transactional
public RecolectorAlimentoDTO recolectarDatos(
        Long idUsuario,
        DeteccionRequestDTO request) {

    if (request.getConfianza().doubleValue() < 69.0) {

        return RecolectorAlimentoDTO.builder()
                .idDeteccion(null)
                .alimentoDetectado(request.getAlimento().trim())
                .confianza(request.getConfianza())
                .producto(null)
                .recetas(List.of())
                .compatibilidades(List.of())
                .mensajeInicial(
                        "No pude reconocer el alimento con suficiente confianza. "
                                + "Intenta tomar una fotografía más clara o utiliza uno de los alimentos compatibles con NutriScan.")
                .build();
    }

    Cliente cliente = clienteRepository.findByUsuarioIdUsuario(idUsuario)
            .orElseThrow(() -> new RecursoNoEncontradoException(
                    "No existe un perfil de cliente para el usuario autenticado"));

    String etiqueta = request.getAlimento().trim();
    Producto producto = buscarProducto(etiqueta);

    HistorialDeteccion historial = historialRepository.save(
            HistorialDeteccion.builder()
                    .cliente(cliente)
                    .producto(producto)
                    .etiquetaDetectada(etiqueta)
                    .confianza(request.getConfianza())
                    .build());

    List<RecetaDTO> recetas = recetaRepository
            .listarActivasPorProducto(producto.getIdProducto())
            .stream()
            .map(recetaMapper::toDto)
            .toList();

    List<CompatibilidadSaludDTO> compatibilidades =
            obtenerCompatibilidades(cliente.getIdCliente(), producto.getIdProducto());

    return RecolectorAlimentoDTO.builder()
            .idDeteccion(historial.getIdHistorialDeteccion())
            .alimentoDetectado(etiqueta)
            .confianza(request.getConfianza())
            .producto(productoMapper.toDto(producto))
            .recetas(recetas)
            .compatibilidades(compatibilidades)
            .mensajeInicial(crearMensajeInicial(producto, recetas, compatibilidades))
            .build();
}

    @Override
    @Transactional
 public List<HistorialDeteccionDTO> listarHistorial(Long idUsuario) {
        return historialRepository.listarPorUsuario(idUsuario)
                .stream()
                .map(historialMapper::toDto)
                .toList();
    }

private Producto buscarProducto(String etiqueta) {
        return imagenProductoRepository
                .findFirstByEtiquetaIaIgnoreCaseOrderByFechaCargaDesc(etiqueta)
                .flatMap(imagen -> productoRepository.findById(imagen.getIdProducto()))
                .filter(producto -> Boolean.TRUE.equals(producto.getActivo()))
                .or(() -> productoRepository.findFirstByNombreIgnoreCaseAndActivoTrue(etiqueta))
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La etiqueta detectada no está vinculada a un producto activo: " + etiqueta));
    }

private List<CompatibilidadSaludDTO> obtenerCompatibilidades(
            Long idCliente,
            Long idProducto) {

        Map<Long, EnfermedadProducto> relaciones = enfermedadProductoRepository
                .listarPorProducto(idProducto)
                .stream()
                .collect(Collectors.toMap(
                        EnfermedadProducto::getIdEnfermedad,
                        Function.identity()));

        return clienteEnfermedadRepository.findByClienteIdCliente(idCliente)
                .stream()
                .filter(clienteEnfermedad ->
                        relaciones.containsKey(clienteEnfermedad.getEnfermedad().getIdEnfermedad()))
                .map(clienteEnfermedad -> mapCompatibilidad(clienteEnfermedad, relaciones))
                .toList();
    }

private CompatibilidadSaludDTO mapCompatibilidad(
            ClienteEnfermedad clienteEnfermedad,
            Map<Long, EnfermedadProducto> relaciones) {

        Long idEnfermedad = clienteEnfermedad.getEnfermedad().getIdEnfermedad();
        return CompatibilidadSaludDTO.builder()
                .idEnfermedad(idEnfermedad)
                .enfermedad(clienteEnfermedad.getEnfermedad().getNombre())
                .nivelCompatibilidad(relaciones.get(idEnfermedad).getNivelCompatibilidad())
                .build();
    }

private String crearMensajeInicial(
        Producto producto,
        List<RecetaDTO> recetas,
        List<CompatibilidadSaludDTO> compatibilidades) {

    StringBuilder salud = new StringBuilder();

    if (compatibilidades.isEmpty()) {

        salud.append("No hay alertas configuradas para tu historial clínico.");

    } else {

        for (CompatibilidadSaludDTO compatibilidad : compatibilidades) {

            switch (compatibilidad.getNivelCompatibilidad()) {

                case "RECOMENDADO":
                    salud.append("✅ Este alimento es recomendado para ")
                          .append(compatibilidad.getEnfermedad())
                          .append(". ");
                    break;

                case "RIESGOSO":
                    salud.append("⚠️ Este alimento puede consumirse con precaución debido a ")
                          .append(compatibilidad.getEnfermedad())
                          .append(". ");
                    break;

                case "NO_APTO":
                    salud.append("❌ Este alimento no es apto para personas con ")
                          .append(compatibilidad.getEnfermedad())
                          .append(". ");
                    break;

                default:
                    break;
            }
        }
    }

    String receta = recetas.isEmpty()
            ? "No hay recetas registradas para este alimento."
            : "Puedes preguntarme por una receta fácil, normal o avanzada.";

    return "Detecté " + producto.getNombre() + ". "
            + salud
            + receta;
}

 private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}

package com.example.nutriScan.RedNeuronal.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Acceso.repository.ClienteRepository;
import com.example.nutriScan.Producto.entity.Producto;
import com.example.nutriScan.RedNeuronal.client.GroqClient;
import com.example.nutriScan.RedNeuronal.dto.ChatRequestDTO;
import com.example.nutriScan.RedNeuronal.dto.RecetaDTO;
import com.example.nutriScan.RedNeuronal.dto.RespuestaIaDTO;
import com.example.nutriScan.RedNeuronal.entity.HistorialDeteccion;
import com.example.nutriScan.RedNeuronal.mappers.RecetaMapper;
import com.example.nutriScan.RedNeuronal.repository.HistorialDeteccionRepository;
import com.example.nutriScan.RedNeuronal.repository.RecetaRepository;
import com.example.nutriScan.RedNeuronal.service.IaService;
import com.example.nutriScan.RedNeuronal.service.RegistroRecetasService;
import com.example.nutriScan.common.exception.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IaServiceImpl implements IaService {

    private final ClienteRepository clienteRepository;
    private final RegistroRecetasService registroRecetasService;

    private static final String INSTRUCCIONES = """
Eres NutriScan, un asistente de alimentación y nutrición integrado en una aplicación web.
Responde siempre en español.
No digas que eres Groq, Llama, un modelo de IA o un asistente virtual.
Solo puedes hablar sobre alimentos, recetas, nutrición, ingredientes y preparación de comidas.
No inventes datos. Usa únicamente la información enviada por el backend.
No diagnostiques enfermedades ni des recomendaciones médicas. Si el usuario pregunta sobre salud, limita tu respuesta a la información proporcionada por la aplicación.
El backend ya realizó la detección del alimento, obtuvo la información nutricional y seleccionó la receta cuando corresponda.
Nunca menciones nombres de campos internos, estructuras JSON, DTO, base de datos ni información técnica.
Si el backend todavía no seleccionó una receta, conversa naturalmente con el usuario e invítalo a elegir una receta fácil, media o avanzada según sus preferencias.
Si el backend ya seleccionó una receta, presenta únicamente esa receta de forma natural.
Cuando presentes una receta incluye de forma natural:
- nombre,
- breve descripción,
- tiempo aproximado de preparación,
- instrucciones resumidas,
- valor nutricional estimado.
No enumeres los campos técnicos ni copies literalmente la información recibida.
Transforma los datos en una conversación agradable y fácil de leer.
Si el usuario agradece, despídete de forma breve y amable.
Usa un tono cercano, claro y útil.
No uses Markdown.
No uses **, *, # ni formatos especiales.
Responde siempre como texto plano.
""";

    private final HistorialDeteccionRepository historialRepository;
    private final RecetaRepository recetaRepository;
    private final RecetaMapper recetaMapper;
    private final GroqClient groqClient;

@Override
@Transactional
public RespuestaIaDTO responderChat(Long idUsuario, ChatRequestDTO request) {

    Cliente cliente = clienteRepository.findByUsuarioIdUsuario(idUsuario)
        .orElseThrow(() -> new RecursoNoEncontradoException(
                "No existe un perfil de cliente para el usuario autenticado"));

    HistorialDeteccion deteccion = historialRepository
            .buscarDelUsuario(request.getIdDeteccion(), idUsuario)
            .orElseThrow(() -> new RecursoNoEncontradoException(
                    "La detección no existe o no pertenece al usuario"));

    Producto producto = deteccion.getProducto();

    List<RecetaDTO> recetas = recetaRepository
            .listarActivasPorProducto(producto.getIdProducto())
            .stream()
            .map(recetaMapper::toDto)
            .toList();

    String mensajeUsuario = request.getMensaje();

    if (mensajeUsuario == null || mensajeUsuario.trim().isEmpty()) {
        throw new IllegalArgumentException("Respuesta vacía");
    }

    String intencion = interpretarIntencion(mensajeUsuario);

    if ("AGRADECIMIENTO".equals(intencion)) {

        String respuesta = groqClient.completar(
                INSTRUCCIONES,
                "El usuario agradeció la ayuda. Responde de forma breve, amable y natural. No ofrezcas otra receta.");

        return RespuestaIaDTO.builder()
                .mensajeIa(respuesta)
                .dificultadUsada(request.getDificultadUsada())
                .charlaFinalizada(true)
                .build();
    }

    String dificultad;

    if ("OTRA_RECETA".equals(intencion)) {
        dificultad = obtenerOtraDificultad(request.getDificultadUsada());

        if (dificultad == null) {

            String respuesta = groqClient.completar(
                    INSTRUCCIONES,
                    "Ya mostraste todas las recetas disponibles para este alimento. Despídete amablemente y desea buen provecho.");

            return RespuestaIaDTO.builder()
                    .mensajeIa(respuesta)
                    .dificultadUsada(request.getDificultadUsada())
                    .charlaFinalizada(true)
                    .build();
        }

    } else {

        dificultad = interpretarDificultad(mensajeUsuario);
    }

    System.out.println("Dificultad interpretada IA: " + dificultad);

    RecetaDTO receta = seleccionarRecetaPorDificultad(recetas, dificultad);

    if (receta == null) {
        throw new RecursoNoEncontradoException("No encontré una receta para la dificultad seleccionada.");
    }

    registroRecetasService.guardar(
        cliente.getIdCliente(),
        receta);

    String contexto = crearContexto(
            producto,
            receta,
            recetas,
            mensajeUsuario);

    String respuesta = groqClient.completar(
            INSTRUCCIONES,
            contexto);

    return RespuestaIaDTO.builder()
            .mensajeIa(respuesta)
            .dificultadUsada(dificultad)
            .charlaFinalizada(false)
            .receta(receta)
            .build();
}

private String interpretarDificultad(String respuestaUsuario) {

    String mensaje = "El usuario respondió: \"" + respuestaUsuario + "\". "
            + "Interpreta qué dificultad quiere para una receta. "
            + "Responde únicamente una de estas tres palabras: FACIL, MEDIO o AVANZADO. "
            + "FACIL significa algo sencillo, rápido, básico o con poco esfuerzo. "
            + "MEDIO significa algo normal, común o intermedio. "
            + "AVANZADO significa algo elaborado, especial, elegante o más complejo. "
            + "No expliques nada, solo responde la palabra.";

    String respuesta = groqClient.completar(INSTRUCCIONES, mensaje);

    if (respuesta == null) {
        return null;
    }

    respuesta = respuesta.trim().toUpperCase();

    if (respuesta.contains("FACIL") || respuesta.contains("FÁCIL")) {
        return "FACIL";
    }

    if (respuesta.contains("MEDIO")) {
        return "MEDIO";
    }

    if (respuesta.contains("AVANZADO")) {
        return "AVANZADO";
    }

    return null;
}

private RecetaDTO seleccionarRecetaPorDificultad(List<RecetaDTO> recetas, String dificultad) {

    if (dificultad == null || recetas == null || recetas.isEmpty()) {
        return null;
    }

    String dificultadNormalizada = dificultad.trim().toUpperCase();

    return recetas.stream()
            .filter(receta -> dificultadNormalizada.equalsIgnoreCase(receta.getDificultad()))
            .findFirst()
            .orElse(null);
}

private String crearContexto(
        Producto producto,
        RecetaDTO receta,
        List<RecetaDTO> recetas,
        String mensajeUsuario) {

    if (receta == null) {

        return "Producto detectado: " + producto.getNombre() + ". "
                + "Valor nutricional: "
                + "Calorías " + producto.getCalorias() + ", "
                + "Proteínas " + producto.getProteinas() + ", "
                + "Carbohidratos " + producto.getCarbohidratos() + ", "
                + "Grasas " + producto.getGrasas() + ", "
                + "Azúcares " + producto.getAzucares() + ", "
                + "Sodio " + producto.getSodio() + ". "
                + "Existen " + recetas.size() + " recetas para este alimento. "
                + "Mensaje del usuario: " + mensajeUsuario + ".";
    }

    return "Alimento detectado: " + producto.getNombre() + ". "
            + "El usuario eligió: " + receta.getDificultad() + ". "
            + "Nombre receta: " + receta.getNombre() + ". "
            + "Descripción: " + receta.getDescripcion() + ". "
            + "Instrucciones: " + receta.getInstrucciones() + ". "
            + "Tiempo: " + receta.getTiempoPreparacion() + " minutos. "
            + "Valor nutricional: " + receta.getValorNutricional() + ".";
}

private String interpretarIntencion(String texto) {

    String mensaje = "El usuario escribió: \"" + texto + "\". "
            + "Clasifica su intención. Responde solo una palabra: "
            + "AGRADECIMIENTO si está agradeciendo, "
            + "OTRA_RECETA si pide otra receta, "
            + "RECETA si está eligiendo o pidiendo una receta. "
            + "No expliques nada.";

    String respuesta = groqClient.completar(INSTRUCCIONES, mensaje);

    if (respuesta == null) {
        return "RECETA";
    }

    respuesta = respuesta.trim().toUpperCase();

    if (respuesta.contains("AGRADECIMIENTO")) {
        return "AGRADECIMIENTO";
    }

    if (respuesta.contains("OTRA_RECETA")) {
        return "OTRA_RECETA";
    }

    return "RECETA";
}

private String obtenerOtraDificultad(String dificultadUsada) {

    if (dificultadUsada == null) {
        return "FACIL";
    }

    dificultadUsada = dificultadUsada.trim().toUpperCase();

    switch (dificultadUsada) {

        case "FACIL":
            return "MEDIO";

        case "MEDIO":
            return "AVANZADO";

        case "AVANZADO":
            return null;

        default:
            return null;
    }
}
}



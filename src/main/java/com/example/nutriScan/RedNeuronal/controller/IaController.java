package com.example.nutriScan.RedNeuronal.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.example.nutriScan.RedNeuronal.dto.ChatRequestDTO;
import com.example.nutriScan.RedNeuronal.dto.DeteccionRequestDTO;
import com.example.nutriScan.RedNeuronal.dto.HistorialDeteccionDTO;
import com.example.nutriScan.RedNeuronal.dto.PrediccionDTO;
import com.example.nutriScan.RedNeuronal.dto.RecolectorAlimentoDTO;
import com.example.nutriScan.RedNeuronal.dto.RespuestaIaDTO;
import com.example.nutriScan.RedNeuronal.service.IaService;
import com.example.nutriScan.RedNeuronal.service.RecolectorAlimentoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.io.IOException;

@RestController
@RequestMapping("/api/red-neuronal")
@RequiredArgsConstructor
public class IaController {

    private final RecolectorAlimentoService recolectorAlimentoService;
    private final IaService iaService;

    /** URL base del microservicio de IA (FastAPI). En Railway se define con IA_SERVICE_URL. */
    @Value("${ia.service.url:http://localhost:8000}")
    private String iaServiceUrl;

    @PostMapping("/predecir")
    //@PreAuthorize("hasAuthority('escaneos.chat')")
    public ResponseEntity<PrediccionDTO> predecir(
            @RequestParam("imagen") MultipartFile imagen) throws IOException {

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        body.add("file", new ByteArrayResource(imagen.getBytes()) {
            @Override
            public String getFilename() {
                return imagen.getOriginalFilename();
            }
        });

        HttpEntity<MultiValueMap<String, Object>> entity =
                new HttpEntity<>(body, headers);

        ResponseEntity<PrediccionDTO> response =
                restTemplate.postForEntity(
                        iaServiceUrl + "/predict",
                        entity,
                        PrediccionDTO.class);

        return ResponseEntity.ok(response.getBody());
    }

    @PostMapping("/detecciones")
    //@PreAuthorize("hasAuthority('escaneos.chat')")
    public ResponseEntity<RecolectorAlimentoDTO> registrarDeteccion(
            @RequestParam("idUsuario") Long idUsuario,
            @Valid @RequestBody DeteccionRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                recolectorAlimentoService.recolectarDatos(
                        idUsuario,
                        request));
    }

    @GetMapping("/listar-detecciones")
    //@PreAuthorize("hasAuthority('escaneos.chat')")
    public ResponseEntity<List<HistorialDeteccionDTO>> miHistorial(
            @RequestParam("idUsuario") Long idUsuario) {

        return ResponseEntity.ok(
                recolectorAlimentoService.listarHistorial(idUsuario));
    }

    @PostMapping("/chat")
    //@PreAuthorize("hasAuthority('escaneos.chat')")
    public ResponseEntity<RespuestaIaDTO> conversar(
            @RequestParam("idUsuario") Long idUsuario,
            @Valid @RequestBody ChatRequestDTO request) {

        return ResponseEntity.ok(
                iaService.responderChat(
                        idUsuario,
                        request));
    }

}
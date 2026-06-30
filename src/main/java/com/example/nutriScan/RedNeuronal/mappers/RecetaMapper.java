package com.example.nutriScan.RedNeuronal.mappers;

import org.springframework.stereotype.Component;

import com.example.nutriScan.RedNeuronal.dto.RecetaDTO;
import com.example.nutriScan.RedNeuronal.entity.Receta;

@Component
public class RecetaMapper {

    public RecetaDTO toDto(Receta receta) {
        if (receta == null) {
            return null;
        }

        return RecetaDTO.builder()
                .idReceta(receta.getIdReceta())
                .nombre(receta.getNombre())
                .descripcion(receta.getDescripcion())
                .instrucciones(receta.getInstrucciones())
                .tiempoPreparacion(receta.getTiempoPreparacion())
                .dificultad(receta.getDificultad())
                .valorNutricional(receta.getValorNutricional())
                .imagenUrl(receta.getImagenUrl())
                .build();
    }
}

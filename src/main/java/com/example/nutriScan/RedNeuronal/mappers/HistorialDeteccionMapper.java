package com.example.nutriScan.RedNeuronal.mappers;

import org.springframework.stereotype.Component;

import com.example.nutriScan.RedNeuronal.dto.HistorialDeteccionDTO;
import com.example.nutriScan.RedNeuronal.entity.HistorialDeteccion;

@Component
public class HistorialDeteccionMapper {

    public HistorialDeteccionDTO toDto(HistorialDeteccion historial) {
        if (historial == null) {
            return null;
        }

        return HistorialDeteccionDTO.builder()
                .idDeteccion(historial.getIdHistorialDeteccion())
                .idProducto(historial.getProducto().getIdProducto())
                .producto(historial.getProducto().getNombre())
                .etiquetaDetectada(historial.getEtiquetaDetectada())
                .confianza(historial.getConfianza())
                .rutaImagen(historial.getRutaImagen())
                .fecha(historial.getFecha())
                .build();
    }
}

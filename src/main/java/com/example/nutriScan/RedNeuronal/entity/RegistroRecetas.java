package com.example.nutriScan.RedNeuronal.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "registro_receta", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroRecetas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idRegistroReceta;

    @Column(name = "idcliente", nullable =false)
    private Long idCliente;

    @Column(name = "idreceta", nullable = false)
    private Long idReceta;

    @Column(name = "imagen_url", nullable = false, length = 255)
    private String imagenUrl;

    @Column(name = "receta", columnDefinition = "TEXT", nullable = false)
    private String receta;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @PrePersist
    void asignarFecha() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }
}
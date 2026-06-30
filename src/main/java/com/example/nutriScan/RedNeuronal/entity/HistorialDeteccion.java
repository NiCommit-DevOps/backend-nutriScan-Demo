package com.example.nutriScan.RedNeuronal.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.nutriScan.Acceso.entity.Cliente;
import com.example.nutriScan.Producto.entity.Producto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "historial_deteccion", schema = "public")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistorialDeteccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idHistorialDeteccion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idcliente", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idproducto", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Producto producto;

    @Column(name = "etiqueta_detectada", nullable = false, length = 150)
    private String etiquetaDetectada;

    @Column(name = "confianza", nullable = false, precision = 5, scale = 2)
    private BigDecimal confianza;

    @Column(name = "ruta_imagen", length = 255)
    private String rutaImagen;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @PrePersist
    void asignarFecha() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }
}

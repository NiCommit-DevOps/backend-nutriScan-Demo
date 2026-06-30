package com.example.nutriScan.RedNeuronal.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrediccionDTO {

    private String alimento;
    private Double confianza;

}

package com.pedrofranceschi.orderapi.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoriaResponseDTO {
    private Long id;
    private String nome;
}

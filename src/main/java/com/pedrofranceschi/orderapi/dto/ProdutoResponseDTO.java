package com.pedrofranceschi.orderapi.dto;


import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoResponseDTO {

    private Long id;

    private String nome;

    private String descricao;

    private BigDecimal preco;

    private MarcaResponseDTO marca;

    private List<CategoriaResponseDTO> categorias;


}

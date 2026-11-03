package com.pedrofranceschi.orderapi.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoRequestDTO {

    @NotBlank(message = "O nome no produto e obrigatorio")
    @Size(max = 150, message = "o nome deve ter no maximo 150 caracteres")
    private String nome;

    @NotBlank(message = "A descrição do produto e obrigatoria")
    @Size(max = 500, message = "A descrição deve ter no maximo 500 caracteres")
    private String descricao;

    @NotNull(message = "O preço do produto e obrigatorio")
    @Positive(message = "O preço deve ser maior que zero")
    private BigDecimal preco;

    @NotNull(message = "O fornecedor é obrigatório")
    private Long fornecedorId;

    @NotNull(message = "O prazo de entrega é obrigatório")
    @Future(message = "A data de entrega deve ser futura")
    private LocalDate prazoEntrega;

    @NotNull(message = "A marca é obrigatória")
    private Long marcaID;

    @NotEmpty(message = "Informe pelo menos uma categoria")
    private List<Long> categoriasIds;
}

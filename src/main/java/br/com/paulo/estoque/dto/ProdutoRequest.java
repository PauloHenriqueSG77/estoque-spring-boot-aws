package br.com.paulo.estoque.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Entrada validada: nome com tamanho, quantidades dentro de faixa sã. */
public record ProdutoRequest(
        @NotBlank @Size(max = 100) String nome,
        @Min(0) @Max(1_000_000) int quantidade,
        @Min(0) @Max(1_000_000) int estoqueMinimo) {
}

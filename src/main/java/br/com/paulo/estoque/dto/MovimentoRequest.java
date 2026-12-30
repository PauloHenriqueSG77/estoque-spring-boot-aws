package br.com.paulo.estoque.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

/** Movimento sempre positivo e com teto; o sinal quem decide é a rota. */
public record MovimentoRequest(@Positive @Max(1_000_000) int quantidade) {
}

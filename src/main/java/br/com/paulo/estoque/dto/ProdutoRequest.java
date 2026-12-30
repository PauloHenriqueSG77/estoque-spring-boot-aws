package br.com.paulo.estoque.dto;
import jakarta.validation.constraints.*;
public record ProdutoRequest(@NotBlank String nome,@Min(0) int quantidade,@Min(0) int estoqueMinimo){}

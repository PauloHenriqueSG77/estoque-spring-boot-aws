package br.com.paulo.estoque.dto;
import jakarta.validation.constraints.*;
public record MovimentoRequest(@Positive int quantidade){}

package com.aprado.transacaoApi.dto;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.PastOrPresent;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para criar uma nova transação.")
public record TransacaoDTO(
    @Schema(description = "Valor em decimal com ponto flutuante da transação", example = "123.45")
    @NotNull(message = "Value can not be empty")
    @PositiveOrZero(message = "Value can not be negative")
    Double valor,

    @Schema(description = "Data/Hora no padrão ISO 8601 em que a transação aconteceu. Não pode ser no futuro", example = "2020-08-07T12:34:56.789-03:00")
    @NotNull(message = "Data Hora can not be empty")
    @PastOrPresent(message = "Data Hora can not be in the future")
    OffsetDateTime dataHora
) {}

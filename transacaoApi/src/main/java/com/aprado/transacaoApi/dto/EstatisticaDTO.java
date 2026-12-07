package com.aprado.transacaoApi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados que representam as estatisticas geradas")
public record EstatisticaDTO(
    @Schema(description = "Informa a quantidade de transações que se enquadraram na janela de tempo.", example = "10")
    Long count,
    @Schema(description = "Informa a soma total do valor das transações da janela de tempo.", example = "1234.56")
    Double sum,
    @Schema(description = "Informa a média do valor das transações da janela de tempo.", example = "123.456")
    Double avg,
    @Schema(description = "Informa o menor valor das transações da janela de tempo.", example = "12.34")
    Double min,
    @Schema(description = "Informa o maior valor das transações da janela de tempo.", example = "123.56")
    Double max
) {}

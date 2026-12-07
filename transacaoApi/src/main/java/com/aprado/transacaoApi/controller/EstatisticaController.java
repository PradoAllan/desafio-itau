package com.aprado.transacaoApi.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;

import com.aprado.transacaoApi.dto.EstatisticaDTO;
import com.aprado.transacaoApi.service.EstatisticaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/estatistica")
@Tag(name = "Estatisticas", description = "Gera as estatisticas com as transações em memória a partir de uma janela configurável de tempo.")
public class EstatisticaController {

    private final EstatisticaService estatisticaService;

    public EstatisticaController(EstatisticaService estatisticaService) {
        this.estatisticaService = estatisticaService;
    }
    
    @Operation(
        summary = "Gera as estatisticas",
        description = "As estatisticas são geradas a partir de uma janela configurável de tempo que, por padrão, é de 60 segundos. Logo, esse tempo pode variar."
    )
    @ApiResponse(responseCode = "200", description = "Estatisticas geradas com sucesso",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = EstatisticaDTO.class),
            examples = {
                @ExampleObject(
                    name = "comTransações",
                    description = "Quando existem transações em memória que se enquadram na janela de tempo",
                    summary = "Com Transações",
                    value = """
                        {
                        "count": 1,
                        "sum": 123.45,
                        "avg": 123.45,
                        "min": 123.45,
                        "max": 123.45
                        }
                    """
                ),
                @ExampleObject(
                    name = "semTransações",
                    description = "Quando não existem transações em memória que se enquadram na janela de tempo as estatisticas voltam zeradas",
                    summary = "Sem Transações",
                    value = """
                        {
                        "count": 0,
                        "sum": 0.0,
                        "avg": 0.0,
                        "min": 0.0,
                        "max": 0.0
                        }
                    """
                ),
            }
        )
    )
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public EstatisticaDTO generateStatistics() {
        return estatisticaService.getStatistics();
    }
}

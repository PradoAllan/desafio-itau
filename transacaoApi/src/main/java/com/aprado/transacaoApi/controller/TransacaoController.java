package com.aprado.transacaoApi.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import com.aprado.transacaoApi.dto.TransacaoDTO;
import com.aprado.transacaoApi.service.TransacaoService;

@RestController
@RequestMapping("/transacao")
@Tag(name = "Transações", description = "Gerencia as Transações.")
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @Operation(
        summary = "Cria uma nova transação",
        description = "Para que a nova transação seja criada, ela precisa estar dentro do padrão."
    )
    @ApiResponse(responseCode = "201", description = "Transação criada com sucesso")
    @ApiResponse(responseCode = "422", description = "Transação não foi aceita por quebra de padrão")
    @ApiResponse(responseCode = "400", description = "Não foi possível compreender a requisição")
    @PostMapping
    public ResponseEntity<Void> createTransacao(@Valid @RequestBody TransacaoDTO transacao) {
        transacaoService.addTransacao(transacao);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(
        summary = "Deleta todas as transações em memória"
    )
    @ApiResponse(responseCode = "200", description = "Transações deletadas")
    @DeleteMapping
    public ResponseEntity<Void> deleteTransacao() {
        transacaoService.deleteAll();
        return ResponseEntity.ok().build();
    }
}

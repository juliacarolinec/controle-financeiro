package com.julia.controlefinanceiro.controller;

import com.julia.controlefinanceiro.dto.SaldoResponseDTO;
import com.julia.controlefinanceiro.dto.TransacaoRequestDTO;
import com.julia.controlefinanceiro.dto.TransacaoResponseDTO;
import com.julia.controlefinanceiro.model.Tipo;
import com.julia.controlefinanceiro.service.TransacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
@RestController
public class TransacaoController {

    private final TransacaoService service;

    @GetMapping("/transacoes")
    public ResponseEntity<Page<TransacaoResponseDTO>> listarTransacoes(Pageable pageable){
        Page<TransacaoResponseDTO> transacoes = service.listarTransacoes(pageable);
        return ResponseEntity.ok(transacoes);
    }

    @GetMapping("/transacoes/{id}")
    public ResponseEntity<TransacaoResponseDTO> buscarTransacao(@PathVariable Long id){
        TransacaoResponseDTO transacao = service.buscarTransacao(id);
        return ResponseEntity.ok(transacao);
    }

    @PostMapping("/transacoes")
    public ResponseEntity<TransacaoResponseDTO> adicionarNovaTransacao(@Valid @RequestBody TransacaoRequestDTO novaTransacao){
        TransacaoResponseDTO transacao = service.adicionarNovaTransacao(novaTransacao);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(transacao.getId()).toUri();
        return ResponseEntity.created(location).body(transacao);
    }

    @PutMapping("/transacoes/{id}")
    public ResponseEntity<TransacaoResponseDTO> editarTransacao(@PathVariable Long id,
                                    @Valid @RequestBody TransacaoRequestDTO transacaoAlterada){
        TransacaoResponseDTO transacao = service.editarTransacao(id, transacaoAlterada);
        return ResponseEntity.ok(transacao);
    }

    @DeleteMapping("/transacoes/{id}")
    public ResponseEntity<Void> deletarTransacao(@PathVariable Long id){
         service.deletarTransacao(id);
         return ResponseEntity.noContent().build();
    }

    @GetMapping("/transacoes/tipo/{tipo}")
    public List<TransacaoResponseDTO> pesquisarPorTipo(@PathVariable Tipo tipo){
        return service.pesquisarPorTipo(tipo);
    }

    @GetMapping("/transacoes/data")
    public List<TransacaoResponseDTO> pesquisarPorData(@RequestParam LocalDate data){
        return service.pesquisarPorData(data);
    }

    @GetMapping("/transacoes/periodo")
    public List<TransacaoResponseDTO> pesquisarTransacoesPorPeriodo(@RequestParam LocalDate inicio, @RequestParam LocalDate fim){
        return service.pesquisarPorPeriodo(inicio, fim);
    }

    @GetMapping("/transacoes/saldo")
    public SaldoResponseDTO calcularSaldo(){
        return service.calcularSaldo();
    }

    @GetMapping("/transacoes/saldo/periodo")
    public SaldoResponseDTO calcularSaldoPorPeriodo(@RequestParam LocalDate inicio,
                                                    @RequestParam LocalDate fim){
        return service.calcularSaldoPorPeriodo(inicio, fim);
    }

    @GetMapping("/transacoes/filtro")
    public ResponseEntity<Page<TransacaoResponseDTO>> pesquisarPorTipoEPeriodo(@RequestParam Tipo tipo,
                                                                    @RequestParam LocalDate inicio,
                                                                    @RequestParam LocalDate fim,
                                                                    Pageable pageable){
        Page<TransacaoResponseDTO> transacoes = service.pesquisarPorTipoEPeriodo(tipo, inicio, fim, pageable);
        if(!transacoes.isEmpty()){
            return ResponseEntity.ok(transacoes);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/transacoes/pesquisa")
    public ResponseEntity<Page<TransacaoResponseDTO>> pesquisar(@RequestParam(required = false) Tipo tipo,
                                                     @RequestParam(required = false) String descricao,
                                                     Pageable pageable){
        if (tipo == null && descricao == null) {
            throw new IllegalArgumentException(
                    "Informe pelo menos um filtro para realizar a pesquisa."
            );
        }
        Page<TransacaoResponseDTO> transacaos = service.pesquisa(tipo, descricao, pageable);
        return ResponseEntity.ok(transacaos);
    }
}

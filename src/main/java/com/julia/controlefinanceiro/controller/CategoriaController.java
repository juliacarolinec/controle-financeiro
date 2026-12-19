package com.julia.controlefinanceiro.controller;

import com.julia.controlefinanceiro.dto.CategoriaRequestDTO;
import com.julia.controlefinanceiro.dto.CategoriaResponseDTO;
import com.julia.controlefinanceiro.dto.SaldoResponseDTO;
import com.julia.controlefinanceiro.model.Categoria;
import com.julia.controlefinanceiro.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class CategoriaController {
    private final CategoriaService service;

    @GetMapping("/categorias")
    public ResponseEntity<Page<Categoria>> listarCategorias(Pageable pageable){
       Page<Categoria> categorias = service.listarCategorias(pageable);
        if(!categorias.isEmpty()){
            return ResponseEntity.ok(categorias);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/categorias/{id}")
    public ResponseEntity<Categoria> buscarCategoria(@PathVariable Long id){
        Categoria categoria = service.buscarCategoria(id);
        return ResponseEntity.ok(categoria);
    }

    @PostMapping("/categorias")
    public ResponseEntity<CategoriaResponseDTO> adicionarCategoria(@Valid @RequestBody CategoriaRequestDTO categoria){
        CategoriaResponseDTO novaCategoria = service.adicionarCategoria(categoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(novaCategoria);
    }

    @PutMapping("/categorias/{id}")
    public ResponseEntity<CategoriaResponseDTO> alterarCategoria(@PathVariable Long id,
                                      @Valid @RequestBody CategoriaRequestDTO categoriaAlterada){
        CategoriaResponseDTO categoria = service.alterarCategoria(id, categoriaAlterada);
        return ResponseEntity.ok(categoria);
    }

    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Void> deletarCategoria(@PathVariable Long id){
        service.deletarCategoria(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categorias/{id}/saldo")
    public ResponseEntity<SaldoResponseDTO> calcularSaldoPorId(@PathVariable Long id){
        SaldoResponseDTO saldo = service.calcularSaldoPorCategoria(id);
        return ResponseEntity.ok(saldo);
    }

    @GetMapping("/categorias/nome")
    public Page<Categoria> buscarPorNome (@RequestParam String nome, Pageable pageable){
        return service.buscarPorNome(nome, pageable);
    }
}

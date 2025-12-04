package com.controleestoque.apiestoque.controller;

import java.util.List;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.controleestoque.apiestoque.model.Fornecedor;
import com.controleestoque.apiestoque.repository.FornecedorRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/fornecedores")
@RequiredArgsConstructor
public class FornecedorController {

    private final FornecedorRepository fornecedorRepository;

    @GetMapping
    public List<Fornecedor> getAllFornecedores() {
        return fornecedorRepository.findAll();
    }

    // GET /api/fornecedores/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Fornecedor> getCategoriaById(@PathVariable Long id) {
        // Busca o fornecedor pelo ID. Usa orElse para retornar 404 se não encontrar.
        return fornecedorRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Fornecedor createFornecedor(@RequestBody Fornecedor fornecedor) {
        return fornecedorRepository.save(fornecedor);
    }

    // PUT /api/fornecedor/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Fornecedor> updateFornecedor(
            @PathVariable Long id, @RequestBody Fornecedor fornecedorDetails) {
        // Tenta encontrar o fornecedor existente
        return fornecedorRepository.findById(id)
                .map(fornecedor -> {
                    // Atualiza os dados do fornecedor encontrada
                    fornecedor.setNome(fornecedorDetails.getNome());

                    Fornecedor updatedFornecedor = fornecedorRepository.save(fornecedor);
                    return ResponseEntity.ok(updatedFornecedor);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/fornecedor/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFornecedor(@PathVariable Long id) {
        // Tenta encontrar e deletar
        if (!fornecedorRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        fornecedorRepository.deleteById(id);
        return ResponseEntity.noContent().build(); // Retorna código 204 (No Content)
    }
}

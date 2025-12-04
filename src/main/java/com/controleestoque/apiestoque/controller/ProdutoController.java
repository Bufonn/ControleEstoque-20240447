package com.controleestoque.apiestoque.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.controleestoque.apiestoque.model.Fornecedor;
import com.controleestoque.apiestoque.model.Produto;
import com.controleestoque.apiestoque.repository.ProdutoRepository;

import lombok.RequiredArgsConstructor;

import com.controleestoque.apiestoque.repository.CategoriaRepository;
import com.controleestoque.apiestoque.repository.FornecedorRepository;

@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final FornecedorRepository fornecedorRepository;
    // Estoque é geralmente manipulado via Produto ou separadamente.

    // GET /api/produtos
    @GetMapping
    public List<Produto> getAllProdutos() {
        // Retorna a lista de produtos. Pode ser necessário configurar DTOs para evitar
        // loops infinitos com JSON.
        return produtoRepository.findAll();
    }

    // GET /api/produtos/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Produto> getCategoriaById(@PathVariable Long id) {
        // Busca a categoria pelo ID. Usa orElse para retornar 404 se não encontrar.
        return produtoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/produtos
    // Neste método, assumimos que a Categoria e os Fornecedores já existem
    // e seus IDs são passados no corpo da requisição (ProdutoDTO seria o ideal
    // aqui).
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public ResponseEntity<Produto> createProduto(@RequestBody Produto produto) {

    // 1. Categoria
    if (produto.getCategoria() == null || produto.getCategoria().getId() == null) {
        return ResponseEntity.badRequest().build();
    }

    categoriaRepository.findById(produto.getCategoria().getId())
            .ifPresent(produto::setCategoria);

    // 2. Fornecedores
    if (produto.getFornecedores() != null) {
        Set<Fornecedor> fornecedoresGerenciados = new HashSet<>();

        produto.getFornecedores().forEach(f -> {
            fornecedorRepository.findById(f.getId())
                    .ifPresent(fornecedoresGerenciados::add);
        });

        produto.setFornecedores(fornecedoresGerenciados); // evita duplicações e Lazy issues
    }

    // 3. Estoque (1:1) — FALTAVA ISSO
    if (produto.getEstoque() != null) {
        produto.getEstoque().setProduto(produto);
    }

    // 4. Salvar produto (cascateia estoque)
    Produto savedProduto = produtoRepository.save(produto);

    return ResponseEntity.status(HttpStatus.CREATED).body(savedProduto);
}


    // PUT /api/produtos/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Produto> updateProduto(@PathVariable Long id, @RequestBody Produto produtoDetails) {
        // Tenta encontrar o produto existente
        return produtoRepository.findById(id)
                .map(produto -> {
                    // Atualiza os dados do produto encontrado
                    produto.setNome(produtoDetails.getNome());
                    Produto updatedProduto = produtoRepository.save(produto);
                    return ResponseEntity.ok(updatedProduto);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/produtos/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduto(@PathVariable Long id) {
        // Tenta encontrar e deletar
        if (!produtoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        produtoRepository.deleteById(id);
        return ResponseEntity.noContent().build(); // Retorna código 204 (No Content)
    }

}

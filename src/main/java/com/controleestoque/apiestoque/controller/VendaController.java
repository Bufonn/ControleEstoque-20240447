package com.controleestoque.apiestoque.controller;

import com.controleestoque.apiestoque.model.Venda;
import com.controleestoque.apiestoque.repository.VendaRepository;
import com.controleestoque.apiestoque.service.VendaService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    private final VendaService service;
    private final VendaRepository repo;

    public VendaController(VendaService service, VendaRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @PostMapping
    public Venda registrar(@RequestBody JsonNode json) {
        return service.registrarVenda(json);
    }

    @GetMapping
    public List<Venda> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Venda buscar(@PathVariable Long id) {
        return repo.findById(id).orElse(null);
    }
}

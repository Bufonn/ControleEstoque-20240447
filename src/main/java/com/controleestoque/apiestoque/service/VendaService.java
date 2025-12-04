package com.controleestoque.apiestoque.service;

import com.controleestoque.apiestoque.exception.EstoqueInsuficienteException;
import com.controleestoque.apiestoque.model.*;
import com.controleestoque.apiestoque.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final EstoqueRepository estoqueRepository;

    public VendaService(VendaRepository vendaRepository,
            ClienteRepository clienteRepository,
            ProdutoRepository produtoRepository,
            EstoqueRepository estoqueRepository) {

        this.vendaRepository = vendaRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.estoqueRepository = estoqueRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public Venda registrarVenda(JsonNode json) {

        Long clienteId = json.get("clienteId").asLong();
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        List<ItemVenda> itens = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        JsonNode itensJson = json.get("itens");

        // 1 - verificar estoque de todos os itens
        for (JsonNode item : itensJson) {

            Long produtoId = item.get("produtoId").asLong();
            int quantidadeDesejada = item.get("quantidade").asInt();

            if (quantidadeDesejada <= 0) {
                throw new RuntimeException("Quantidade precisa ser maior que zero");
            }

            Produto produto = produtoRepository.findById(produtoId)
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

            Estoque estoque = estoqueRepository.findByProduto_Id(produtoId)
                    .orElseThrow(() -> new RuntimeException("Estoque não encontrado para o produto " + produtoId));

            if (estoque.getQuantidade() < quantidadeDesejada) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente para o produto: " + produto.getNome());
            }
        }

        // 2 - baixa de estoque e criação da venda
        Venda venda = new Venda();
        venda.setCliente(cliente);

        for (JsonNode item : itensJson) {

            Long produtoId = item.get("produtoId").asLong();
            int quantidadeVendida = item.get("quantidade").asInt();

            Produto produto = produtoRepository.findById(produtoId).get();
            Estoque estoque = estoqueRepository.findByProduto_Id(produtoId).get();

            // baixa no estoque
            estoque.setQuantidade(estoque.getQuantidade() - quantidadeVendida);
            estoqueRepository.save(estoque);

            // item
            ItemVenda it = new ItemVenda();
            it.setProduto(produto);
            it.setQuantidade(quantidadeVendida);
            it.setPrecoUnitario(produto.getPreco());
            it.setVenda(venda);

            itens.add(it);

            total = total.add(produto.getPreco().multiply(BigDecimal.valueOf(quantidadeVendida)));

        }

        venda.setItens(itens);
        venda.setTotal(total);

        return vendaRepository.save(venda);
    }
}

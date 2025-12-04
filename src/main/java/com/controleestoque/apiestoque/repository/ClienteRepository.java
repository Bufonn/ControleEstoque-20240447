package com.controleestoque.apiestoque.repository;

import com.controleestoque.apiestoque.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}

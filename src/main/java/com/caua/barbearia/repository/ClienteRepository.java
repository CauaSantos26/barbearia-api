package com.caua.barbearia.repository;
import com.caua.barbearia.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;




public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}

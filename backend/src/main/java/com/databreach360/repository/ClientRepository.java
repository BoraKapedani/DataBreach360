package com.databreach360.repository;

import com.databreach360.domain.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    boolean existsByCodeIgnoreCase(String code);
    List<Client> findAllByOrderByNameAsc();
    Optional<Client> findByIdAndActiveTrue(Long id);
}

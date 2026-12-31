package com.databreach360.repository;

import com.databreach360.domain.entity.Role;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByCode(String code);
    List<Role> findAllByCodeIn(Collection<String> codes);
    @EntityGraph(attributePaths = {"permissions"})
    List<Role> findAllByOrderByNameAsc();
}

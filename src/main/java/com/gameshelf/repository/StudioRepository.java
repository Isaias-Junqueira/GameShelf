package com.gameshelf.repository;

import com.gameshelf.entity.Studio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudioRepository extends JpaRepository<Studio, Long> {

    List<Studio> findAllByOwnerUsernameOrderByNameAsc(String username);

    Optional<Studio> findByIdAndOwnerUsername(Long id, String username);
}

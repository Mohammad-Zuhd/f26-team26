package _Project.RecLeague_API.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import _Project.RecLeague_API.entity.TeamCaptain;

public interface TeamCaptainRepository
        extends JpaRepository<TeamCaptain, Long> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<TeamCaptain> findByEmailIgnoreCase(String email);
}

package _Project.RecLeague_API.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import _Project.RecLeague_API.entity.SysAdminAccount;

public interface SysAdminAccountRepository
        extends JpaRepository<SysAdminAccount, Long> {

    Optional<SysAdminAccount> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
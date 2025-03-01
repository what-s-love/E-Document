package kz.edocument.repository;

import kz.edocument.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    @Query("select (count(c) > 0) from Client c where c.userId = ?1 and c.organization.apiKey = ?2")
    boolean existsByUserIdAndOrganization_ApiKey(Long userId, String apiKey);

    @Query("select c from Client c where c.userId = ?1 and c.organization.apiKey = ?2")
    Optional<Client> findByUserIdAndOrganization_ApiKey(Long userId, String apiKey);
}

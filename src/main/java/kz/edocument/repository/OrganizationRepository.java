package kz.edocument.repository;

import kz.edocument.model.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    @Query("select o from Organization o where o.apiKey = ?1")
    Optional<Organization> findByApiKey(String apiKey);

    @Query("select (count(o) > 0) from Organization o where o.apiKey = ?1")
    boolean existsByApiKey(String apiKey);
}

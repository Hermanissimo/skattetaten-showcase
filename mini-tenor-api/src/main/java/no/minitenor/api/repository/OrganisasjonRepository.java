package no.minitenor.api.repository;

import no.minitenor.api.entitet.OrganisasjonEntitet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganisasjonRepository extends JpaRepository<OrganisasjonEntitet, String> {}

package no.minitenor.api.repository;

import no.minitenor.api.entitet.PersonEntitet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PersonRepository
        extends JpaRepository<PersonEntitet, String>, JpaSpecificationExecutor<PersonEntitet> {}

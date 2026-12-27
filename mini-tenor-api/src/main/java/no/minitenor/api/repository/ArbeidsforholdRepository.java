package no.minitenor.api.repository;

import no.minitenor.api.entitet.ArbeidsforholdEntitet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArbeidsforholdRepository extends JpaRepository<ArbeidsforholdEntitet, Long> {}

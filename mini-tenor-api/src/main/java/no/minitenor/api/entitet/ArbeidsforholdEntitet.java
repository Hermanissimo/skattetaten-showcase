package no.minitenor.api.entitet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "arbeidsforhold")
public class ArbeidsforholdEntitet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "person_fnr", nullable = false)
    private PersonEntitet person;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "arbeidsgiver_orgnr", nullable = false)
    private OrganisasjonEntitet arbeidsgiver;

    @Column(name = "aarlig_inntekt_nok", nullable = false)
    private int aarligInntektNok;

    @Column(name = "startdato", nullable = false)
    private LocalDate startdato;

    @Column(name = "aktiv", nullable = false)
    private boolean aktiv;

    protected ArbeidsforholdEntitet() {
    }

    public ArbeidsforholdEntitet(
            PersonEntitet person,
            OrganisasjonEntitet arbeidsgiver,
            int aarligInntektNok,
            LocalDate startdato,
            boolean aktiv) {
        this.person = person;
        this.arbeidsgiver = arbeidsgiver;
        this.aarligInntektNok = aarligInntektNok;
        this.startdato = startdato;
        this.aktiv = aktiv;
    }

    public Long getId() {
        return id;
    }

    public PersonEntitet getPerson() {
        return person;
    }

    public OrganisasjonEntitet getArbeidsgiver() {
        return arbeidsgiver;
    }

    public int getAarligInntektNok() {
        return aarligInntektNok;
    }

    public LocalDate getStartdato() {
        return startdato;
    }

    public boolean isAktiv() {
        return aktiv;
    }
}

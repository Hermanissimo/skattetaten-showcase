package no.minitenor.api.entitet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.Sivilstand;

@Entity
@Table(name = "personer")
public class PersonEntitet {

    @Id
    @Column(name = "fnr", length = 11, nullable = false)
    private String fnr;

    @Column(name = "fornavn", length = 100, nullable = false)
    private String fornavn;

    @Column(name = "etternavn", length = 100, nullable = false)
    private String etternavn;

    @Column(name = "foedselsdato", nullable = false)
    private LocalDate foedselsdato;

    @Enumerated(EnumType.STRING)
    @Column(name = "kjoenn", length = 20, nullable = false)
    private Kjoenn kjoenn;

    @Enumerated(EnumType.STRING)
    @Column(name = "sivilstand", length = 20, nullable = false)
    private Sivilstand sivilstand;

    @Column(name = "kommunekode", length = 10, nullable = false)
    private String kommunekode;

    @Column(name = "kommunenavn", length = 100, nullable = false)
    private String kommunenavn;

    @Column(name = "gateadresse", length = 200, nullable = false)
    private String gateadresse;

    @Column(name = "epost", length = 200, nullable = false)
    private String epost;

    @OneToMany(mappedBy = "person", fetch = FetchType.LAZY)
    private List<ArbeidsforholdEntitet> arbeidsforhold = new ArrayList<>();

    protected PersonEntitet() {
    }

    public PersonEntitet(
            String fnr,
            String fornavn,
            String etternavn,
            LocalDate foedselsdato,
            Kjoenn kjoenn,
            Sivilstand sivilstand,
            String kommunekode,
            String kommunenavn,
            String gateadresse,
            String epost) {
        this.fnr = fnr;
        this.fornavn = fornavn;
        this.etternavn = etternavn;
        this.foedselsdato = foedselsdato;
        this.kjoenn = kjoenn;
        this.sivilstand = sivilstand;
        this.kommunekode = kommunekode;
        this.kommunenavn = kommunenavn;
        this.gateadresse = gateadresse;
        this.epost = epost;
    }

    public String getFnr() {
        return fnr;
    }

    public String getFornavn() {
        return fornavn;
    }

    public String getEtternavn() {
        return etternavn;
    }

    public LocalDate getFoedselsdato() {
        return foedselsdato;
    }

    public Kjoenn getKjoenn() {
        return kjoenn;
    }

    public Sivilstand getSivilstand() {
        return sivilstand;
    }

    public String getKommunekode() {
        return kommunekode;
    }

    public String getKommunenavn() {
        return kommunenavn;
    }

    public String getGateadresse() {
        return gateadresse;
    }

    public String getEpost() {
        return epost;
    }

    public List<ArbeidsforholdEntitet> getArbeidsforhold() {
        return arbeidsforhold;
    }
}

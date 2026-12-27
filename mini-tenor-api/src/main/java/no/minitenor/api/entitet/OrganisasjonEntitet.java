package no.minitenor.api.entitet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import no.minitenor.core.domene.Organisasjonsstatus;

@Entity
@Table(name = "organisasjoner")
public class OrganisasjonEntitet {

    @Id
    @Column(name = "orgnr", length = 9, nullable = false)
    private String orgnr;

    @Column(name = "navn", length = 200, nullable = false)
    private String navn;

    @Column(name = "naeringskode", length = 20, nullable = false)
    private String naeringskode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private Organisasjonsstatus status;

    @Column(name = "kommunekode", length = 10, nullable = false)
    private String kommunekode;

    @Column(name = "kommunenavn", length = 100, nullable = false)
    private String kommunenavn;

    protected OrganisasjonEntitet() {
    }

    public OrganisasjonEntitet(
            String orgnr,
            String navn,
            String naeringskode,
            Organisasjonsstatus status,
            String kommunekode,
            String kommunenavn) {
        this.orgnr = orgnr;
        this.navn = navn;
        this.naeringskode = naeringskode;
        this.status = status;
        this.kommunekode = kommunekode;
        this.kommunenavn = kommunenavn;
    }

    public String getOrgnr() {
        return orgnr;
    }

    public String getNavn() {
        return navn;
    }

    public String getNaeringskode() {
        return naeringskode;
    }

    public Organisasjonsstatus getStatus() {
        return status;
    }

    public String getKommunekode() {
        return kommunekode;
    }

    public String getKommunenavn() {
        return kommunenavn;
    }
}

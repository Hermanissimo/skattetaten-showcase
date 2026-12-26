package no.minitenor.core.domene;

public record OrganisasjonOppfoering(
        SyntetiskOrganisasjonsnummer orgnr,
        String navn,
        String naeringskode,
        Organisasjonsstatus status,
        Kommune forretningskommune) {}

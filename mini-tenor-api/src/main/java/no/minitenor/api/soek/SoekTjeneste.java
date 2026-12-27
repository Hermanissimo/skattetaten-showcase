package no.minitenor.api.soek;

import java.util.List;
import no.minitenor.api.entitet.OrganisasjonEntitet;
import no.minitenor.api.entitet.PersonEntitet;
import no.minitenor.api.feil.RessursIkkeFunnetUnntak;
import no.minitenor.api.repository.OrganisasjonRepository;
import no.minitenor.api.repository.PersonRepository;
import no.minitenor.core.kql.KqlParser;
import no.minitenor.core.kql.KqlUttrykk;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SoekTjeneste {

    private final PersonRepository personRepository;
    private final OrganisasjonRepository organisasjonRepository;
    private final KqlTilSpesifikasjonOversetter oversetter;

    public SoekTjeneste(
            PersonRepository personRepository,
            OrganisasjonRepository organisasjonRepository,
            KqlTilSpesifikasjonOversetter oversetter) {
        this.personRepository = personRepository;
        this.organisasjonRepository = organisasjonRepository;
        this.oversetter = oversetter;
    }

    @Transactional(readOnly = true)
    public PersonSoekResultatDto soek(SoekForespoerselDto forespoersel) {
        String kql = (forespoersel != null) ? forespoersel.kql() : null;
        SoekFiltreDto filtre = (forespoersel != null) ? forespoersel.filtre() : null;
        int side = (forespoersel != null && forespoersel.side() != null) ? forespoersel.side() : 0;
        int stoerrelse = (forespoersel != null && forespoersel.stoerrelse() != null) ? forespoersel.stoerrelse() : 20;

        KqlUttrykk uttrykk = (kql != null && !kql.isBlank()) ? KqlParser.parse(kql) : null;
        Specification<PersonEntitet> spec = oversetter.tilSpesifikasjon(uttrykk, filtre);

        Page<PersonEntitet> resultat = personRepository.findAll(
                spec, PageRequest.of(side, stoerrelse, Sort.by("fnr").ascending()));

        List<PersonSoekTreffDto> treff = resultat.getContent().stream()
                .map(this::tilDto)
                .toList();

        String ekkoKql = (kql != null) ? kql.trim() : "";
        String curlEksempel = "curl -s -X POST http://localhost:8080/api/v1/soek "
                + "-H \"Content-Type: application/json\" "
                + "-d '{\"kql\":\"" + ekkoKql.replace("\"", "\\\"") + "\"}'";

        return new PersonSoekResultatDto(
                treff,
                resultat.getTotalElements(),
                side,
                stoerrelse,
                ekkoKql,
                curlEksempel);
    }

    @Transactional(readOnly = true)
    public PersonSoekTreffDto hentPerson(String fnr) {
        PersonEntitet person = personRepository.findById(fnr)
                .orElseThrow(() -> new RessursIkkeFunnetUnntak("Fant ikke syntetisk person med fnr " + fnr));
        return tilDto(person);
    }

    @Transactional(readOnly = true)
    public OrganisasjonDetaljDto hentOrganisasjon(String orgnr) {
        OrganisasjonEntitet org = organisasjonRepository.findById(orgnr)
                .orElseThrow(() -> new RessursIkkeFunnetUnntak("Fant ikke syntetisk organisasjon med orgnr " + orgnr));
        return new OrganisasjonDetaljDto(
                org.getOrgnr(),
                org.getNavn(),
                org.getNaeringskode(),
                org.getStatus(),
                org.getKommunekode(),
                org.getKommunenavn());
    }

    private PersonSoekTreffDto tilDto(PersonEntitet p) {
        List<PersonSoekTreffDto.ArbeidsforholdSammendragDto> arbeidsforhold = p.getArbeidsforhold().stream()
                .map(af -> new PersonSoekTreffDto.ArbeidsforholdSammendragDto(
                        af.getArbeidsgiver().getOrgnr(),
                        af.getArbeidsgiver().getNavn(),
                        af.getArbeidsgiver().getStatus(),
                        af.getAarligInntektNok(),
                        af.isAktiv()))
                .toList();

        return new PersonSoekTreffDto(
                p.getFnr(),
                p.getFornavn(),
                p.getEtternavn(),
                p.getFoedselsdato(),
                p.getKjoenn(),
                p.getSivilstand(),
                p.getKommunekode(),
                p.getKommunenavn(),
                p.getGateadresse(),
                p.getEpost(),
                arbeidsforhold);
    }
}

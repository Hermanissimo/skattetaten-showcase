package no.minitenor.api.generering;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;
import no.minitenor.api.entitet.ArbeidsforholdEntitet;
import no.minitenor.api.entitet.OrganisasjonEntitet;
import no.minitenor.api.entitet.PersonEntitet;
import no.minitenor.api.feil.DatabaseKapasitetUnntak;
import no.minitenor.api.repository.ArbeidsforholdRepository;
import no.minitenor.api.repository.OrganisasjonRepository;
import no.minitenor.api.repository.PersonRepository;
import no.minitenor.core.domene.SyntetiskDatasett;
import no.minitenor.core.generator.SyntetiskDataGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GenereringTjeneste {

    private final PersonRepository personRepository;
    private final OrganisasjonRepository organisasjonRepository;
    private final ArbeidsforholdRepository arbeidsforholdRepository;
    private final long maksPersonerIDb;

    public GenereringTjeneste(
            PersonRepository personRepository,
            OrganisasjonRepository organisasjonRepository,
            ArbeidsforholdRepository arbeidsforholdRepository,
            @Value("${minitenor.generering.maks-personer-i-db:1000}") long maksPersonerIDb) {
        this.personRepository = personRepository;
        this.organisasjonRepository = organisasjonRepository;
        this.arbeidsforholdRepository = arbeidsforholdRepository;
        this.maksPersonerIDb = maksPersonerIDb;
    }

    @Transactional
    public GenererResponsDto generer(GenererForespoerselDto forespoersel) {
        long froeverdi = (forespoersel.froeverdi() != null)
                ? forespoersel.froeverdi()
                : ThreadLocalRandom.current().nextLong(1, 1_000_000);

        SyntetiskDatasett datasett = SyntetiskDataGenerator.genererDatasett(froeverdi, forespoersel.antall());

        if (forespoersel.lagre()) {
            long naavaerende = personRepository.count();
            if (naavaerende + datasett.personer().size() > maksPersonerIDb) {
                throw new DatabaseKapasitetUnntak(
                        "Maksgrense paa " + maksPersonerIDb + " personer i databasen er naadd");
            }
            Map<String, OrganisasjonEntitet> orgKart = datasett.organisasjoner().stream()
                    .map(o -> organisasjonRepository.save(new OrganisasjonEntitet(
                            o.orgnr().verdi(),
                            o.navn(),
                            o.naeringskode(),
                            o.status(),
                            o.forretningskommune().kode(),
                            o.forretningskommune().navn())))
                    .collect(Collectors.toMap(OrganisasjonEntitet::getOrgnr, Function.identity(), (a, b) -> a));

            Map<String, PersonEntitet> personKart = datasett.personer().stream()
                    .map(p -> personRepository.save(new PersonEntitet(
                            p.fnr().verdi(),
                            p.fornavn(),
                            p.etternavn(),
                            p.foedselsdato(),
                            p.kjoenn(),
                            p.sivilstand(),
                            p.bostedskommune().kode(),
                            p.bostedskommune().navn(),
                            p.gateadresse(),
                            p.epost())))
                    .collect(Collectors.toMap(PersonEntitet::getFnr, Function.identity(), (a, b) -> a));

            datasett.arbeidsforhold().forEach(af -> arbeidsforholdRepository.save(new ArbeidsforholdEntitet(
                    personKart.get(af.personFnr().verdi()),
                    orgKart.get(af.arbeidsgiverOrgnr().verdi()),
                    af.aarligInntektNok(),
                    af.startdato(),
                    af.aktiv())));
        }

        return new GenererResponsDto(froeverdi, forespoersel.lagre(), datasett);
    }
}

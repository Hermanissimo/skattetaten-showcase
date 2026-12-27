package no.minitenor.api.oppstart;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import no.minitenor.api.entitet.ArbeidsforholdEntitet;
import no.minitenor.api.entitet.OrganisasjonEntitet;
import no.minitenor.api.entitet.PersonEntitet;
import no.minitenor.api.repository.ArbeidsforholdRepository;
import no.minitenor.api.repository.OrganisasjonRepository;
import no.minitenor.api.repository.PersonRepository;
import no.minitenor.core.domene.SyntetiskDatasett;
import no.minitenor.core.generator.SyntetiskDataGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OppstartDataLaster implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OppstartDataLaster.class);

    private final PersonRepository personRepository;
    private final OrganisasjonRepository organisasjonRepository;
    private final ArbeidsforholdRepository arbeidsforholdRepository;
    private final boolean seedAktivert;
    private final int antallPersoner;
    private final long froeverdi;

    public OppstartDataLaster(
            PersonRepository personRepository,
            OrganisasjonRepository organisasjonRepository,
            ArbeidsforholdRepository arbeidsforholdRepository,
            @Value("${minitenor.oppstart.seed-aktivert:true}") boolean seedAktivert,
            @Value("${minitenor.oppstart.antall-personer:150}") int antallPersoner,
            @Value("${minitenor.oppstart.froeverdi:42}") long froeverdi) {
        this.personRepository = personRepository;
        this.organisasjonRepository = organisasjonRepository;
        this.arbeidsforholdRepository = arbeidsforholdRepository;
        this.seedAktivert = seedAktivert;
        this.antallPersoner = antallPersoner;
        this.froeverdi = froeverdi;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedAktivert || personRepository.count() > 0) {
            return;
        }
        SyntetiskDatasett datasett = SyntetiskDataGenerator.genererDatasett(froeverdi, antallPersoner);

        Map<String, OrganisasjonEntitet> orgKart = datasett.organisasjoner().stream()
                .map(o -> new OrganisasjonEntitet(
                        o.orgnr().verdi(),
                        o.navn(),
                        o.naeringskode(),
                        o.status(),
                        o.forretningskommune().kode(),
                        o.forretningskommune().navn()))
                .map(organisasjonRepository::save)
                .collect(Collectors.toMap(OrganisasjonEntitet::getOrgnr, Function.identity()));

        Map<String, PersonEntitet> personKart = datasett.personer().stream()
                .map(p -> new PersonEntitet(
                        p.fnr().verdi(),
                        p.fornavn(),
                        p.etternavn(),
                        p.foedselsdato(),
                        p.kjoenn(),
                        p.sivilstand(),
                        p.bostedskommune().kode(),
                        p.bostedskommune().navn(),
                        p.gateadresse(),
                        p.epost()))
                .map(personRepository::save)
                .collect(Collectors.toMap(PersonEntitet::getFnr, Function.identity()));

        datasett.arbeidsforhold().forEach(af -> arbeidsforholdRepository.save(new ArbeidsforholdEntitet(
                personKart.get(af.personFnr().verdi()),
                orgKart.get(af.arbeidsgiverOrgnr().verdi()),
                af.aarligInntektNok(),
                af.startdato(),
                af.aktiv())));

        log.info("Lastet inn {} syntetiske personer og {} organisasjoner (froeverdi={})",
                personKart.size(), orgKart.size(), froeverdi);
    }
}

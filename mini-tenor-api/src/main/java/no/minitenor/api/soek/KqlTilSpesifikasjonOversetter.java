package no.minitenor.api.soek;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import no.minitenor.api.entitet.ArbeidsforholdEntitet;
import no.minitenor.api.entitet.OrganisasjonEntitet;
import no.minitenor.api.entitet.PersonEntitet;
import no.minitenor.core.domene.Kjoenn;
import no.minitenor.core.domene.Organisasjonsstatus;
import no.minitenor.core.domene.Sivilstand;
import no.minitenor.core.kql.KqlOperator;
import no.minitenor.core.kql.KqlUttrykk;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class KqlTilSpesifikasjonOversetter {

    public Specification<PersonEntitet> tilSpesifikasjon(KqlUttrykk kql, SoekFiltreDto filtre) {
        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            List<Predicate> predikater = new ArrayList<>();
            if (kql != null) {
                predikater.add(oversett(kql, root, cb));
            }
            if (filtre != null) {
                if (filtre.sivilstand() != null) {
                    predikater.add(cb.equal(root.get("sivilstand"), filtre.sivilstand()));
                }
                if (filtre.kommune() != null && !filtre.kommune().isBlank()) {
                    predikater.add(cb.equal(
                            cb.lower(root.get("kommunenavn")),
                            filtre.kommune().trim().toLowerCase()));
                }
                if (filtre.kjoenn() != null) {
                    predikater.add(cb.equal(root.get("kjoenn"), filtre.kjoenn()));
                }
                if (filtre.ansatt() != null) {
                    if (filtre.ansatt()) {
                        predikater.add(cb.isNotEmpty(root.get("arbeidsforhold")));
                    } else {
                        predikater.add(cb.isEmpty(root.get("arbeidsforhold")));
                    }
                }
                if (filtre.minInntekt() != null) {
                    Join<PersonEntitet, ArbeidsforholdEntitet> af = root.join("arbeidsforhold", JoinType.INNER);
                    predikater.add(cb.greaterThanOrEqualTo(af.get("aarligInntektNok"), filtre.minInntekt()));
                }
                if (filtre.maksInntekt() != null) {
                    Join<PersonEntitet, ArbeidsforholdEntitet> af = root.join("arbeidsforhold", JoinType.INNER);
                    predikater.add(cb.lessThanOrEqualTo(af.get("aarligInntektNok"), filtre.maksInntekt()));
                }
            }
            return cb.and(predikater.toArray(Predicate[]::new));
        };
    }

    private Predicate oversett(KqlUttrykk uttrykk, Root<PersonEntitet> root, CriteriaBuilder cb) {
        return switch (uttrykk) {
            case KqlUttrykk.Og og -> cb.and(oversett(og.venstre(), root, cb), oversett(og.hoeyre(), root, cb));
            case KqlUttrykk.Eller eller -> cb.or(
                    oversett(eller.venstre(), root, cb), oversett(eller.hoeyre(), root, cb));
            case KqlUttrykk.Ikke ikke -> cb.not(oversett(ikke.uttrykk(), root, cb));
            case KqlUttrykk.Sammenligning s -> oversettSammenligning(s, root, cb);
        };
    }

    private Predicate oversettSammenligning(
            KqlUttrykk.Sammenligning s, Root<PersonEntitet> root, CriteriaBuilder cb) {
        return switch (s.felt()) {
            case SIVILSTAND -> sammenlignEnum(root.get("sivilstand"), Sivilstand.valueOf(s.verdi().toUpperCase()), s.operator(), cb);
            case KJOENN -> sammenlignEnum(root.get("kjoenn"), Kjoenn.valueOf(s.verdi().toUpperCase()), s.operator(), cb);
            case KOMMUNE -> sammenlignTekst(root.get("kommunenavn"), s.verdi(), s.operator(), cb);
            case KOMMUNEKODE -> sammenlignTekst(root.get("kommunekode"), s.verdi(), s.operator(), cb);
            case ANSATT -> {
                boolean erAnsatt = Boolean.parseBoolean(s.verdi());
                boolean lik = (s.operator() == KqlOperator.LIK);
                yield (erAnsatt == lik)
                        ? cb.isNotEmpty(root.get("arbeidsforhold"))
                        : cb.isEmpty(root.get("arbeidsforhold"));
            }
            case INNTEKT -> {
                Join<PersonEntitet, ArbeidsforholdEntitet> af = root.join("arbeidsforhold", JoinType.INNER);
                yield sammenlignHeltall(af.get("aarligInntektNok"), Integer.parseInt(s.verdi()), s.operator(), cb);
            }
            case NAERINGSKODE -> {
                Join<PersonEntitet, ArbeidsforholdEntitet> af = root.join("arbeidsforhold", JoinType.INNER);
                Join<ArbeidsforholdEntitet, OrganisasjonEntitet> org = af.join("arbeidsgiver", JoinType.INNER);
                yield sammenlignTekst(org.get("naeringskode"), s.verdi(), s.operator(), cb);
            }
            case ORG_STATUS -> {
                Join<PersonEntitet, ArbeidsforholdEntitet> af = root.join("arbeidsforhold", JoinType.INNER);
                Join<ArbeidsforholdEntitet, OrganisasjonEntitet> org = af.join("arbeidsgiver", JoinType.INNER);
                yield sammenlignEnum(org.get("status"), Organisasjonsstatus.valueOf(s.verdi().toUpperCase()), s.operator(), cb);
            }
            case FOEDSELSAAR -> {
                int aar = Integer.parseInt(s.verdi());
                LocalDate fra = LocalDate.of(aar, 1, 1);
                LocalDate til = LocalDate.of(aar, 12, 31);
                yield switch (s.operator()) {
                    case LIK -> cb.between(root.get("foedselsdato"), fra, til);
                    case ULIK -> cb.not(cb.between(root.get("foedselsdato"), fra, til));
                    case STOERRE_ENN -> cb.greaterThan(root.get("foedselsdato"), til);
                    case STOERRE_ELLER_LIK -> cb.greaterThanOrEqualTo(root.get("foedselsdato"), fra);
                    case MINDRE_ENN -> cb.lessThan(root.get("foedselsdato"), fra);
                    case MINDRE_ELLER_LIK -> cb.lessThanOrEqualTo(root.get("foedselsdato"), til);
                };
            }
            case ALDER -> {
                int alder = Integer.parseInt(s.verdi());
                LocalDate iDag = LocalDate.now();
                LocalDate yngsteDatoForAlder = iDag.minusYears(alder);
                LocalDate eldsteDatoForAlder = iDag.minusYears(alder + 1L).plusDays(1);
                yield switch (s.operator()) {
                    case LIK -> cb.between(root.get("foedselsdato"), eldsteDatoForAlder, yngsteDatoForAlder);
                    case ULIK -> cb.not(cb.between(root.get("foedselsdato"), eldsteDatoForAlder, yngsteDatoForAlder));
                    case STOERRE_ENN -> cb.lessThan(root.get("foedselsdato"), eldsteDatoForAlder);
                    case STOERRE_ELLER_LIK -> cb.lessThanOrEqualTo(root.get("foedselsdato"), yngsteDatoForAlder);
                    case MINDRE_ENN -> cb.greaterThan(root.get("foedselsdato"), yngsteDatoForAlder);
                    case MINDRE_ELLER_LIK -> cb.greaterThanOrEqualTo(root.get("foedselsdato"), eldsteDatoForAlder);
                };
            }
        };
    }

    private <E extends Enum<E>> Predicate sammenlignEnum(
            jakarta.persistence.criteria.Path<E> path, E verdi, KqlOperator op, CriteriaBuilder cb) {
        return (op == KqlOperator.ULIK) ? cb.notEqual(path, verdi) : cb.equal(path, verdi);
    }

    private Predicate sammenlignTekst(
            jakarta.persistence.criteria.Path<String> path, String verdi, KqlOperator op, CriteriaBuilder cb) {
        String normalisert = verdi.trim().toLowerCase();
        return (op == KqlOperator.ULIK)
                ? cb.notEqual(cb.lower(path), normalisert)
                : cb.equal(cb.lower(path), normalisert);
    }

    private Predicate sammenlignHeltall(
            jakarta.persistence.criteria.Path<Integer> path, int verdi, KqlOperator op, CriteriaBuilder cb) {
        return switch (op) {
            case LIK -> cb.equal(path, verdi);
            case ULIK -> cb.notEqual(path, verdi);
            case STOERRE_ENN -> cb.greaterThan(path, verdi);
            case STOERRE_ELLER_LIK -> cb.greaterThanOrEqualTo(path, verdi);
            case MINDRE_ENN -> cb.lessThan(path, verdi);
            case MINDRE_ELLER_LIK -> cb.lessThanOrEqualTo(path, verdi);
        };
    }
}

CREATE TABLE organisasjoner (
    orgnr VARCHAR(9) PRIMARY KEY,
    navn VARCHAR(200) NOT NULL,
    naeringskode VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    kommunekode VARCHAR(10) NOT NULL,
    kommunenavn VARCHAR(100) NOT NULL
);

CREATE TABLE personer (
    fnr VARCHAR(11) PRIMARY KEY,
    fornavn VARCHAR(100) NOT NULL,
    etternavn VARCHAR(100) NOT NULL,
    foedselsdato DATE NOT NULL,
    kjoenn VARCHAR(20) NOT NULL,
    sivilstand VARCHAR(20) NOT NULL,
    kommunekode VARCHAR(10) NOT NULL,
    kommunenavn VARCHAR(100) NOT NULL,
    gateadresse VARCHAR(200) NOT NULL,
    epost VARCHAR(200) NOT NULL
);

CREATE TABLE arbeidsforhold (
    id BIGSERIAL PRIMARY KEY,
    person_fnr VARCHAR(11) NOT NULL REFERENCES personer(fnr) ON DELETE CASCADE,
    arbeidsgiver_orgnr VARCHAR(9) NOT NULL REFERENCES organisasjoner(orgnr) ON DELETE CASCADE,
    aarlig_inntekt_nok INTEGER NOT NULL,
    startdato DATE NOT NULL,
    aktiv BOOLEAN NOT NULL
);

CREATE INDEX idx_personer_sivilstand ON personer(sivilstand);
CREATE INDEX idx_personer_kommunekode ON personer(kommunekode);
CREATE INDEX idx_personer_kommunenavn ON personer(kommunenavn);
CREATE INDEX idx_personer_foedselsdato ON personer(foedselsdato);
CREATE INDEX idx_personer_kjoenn ON personer(kjoenn);
CREATE INDEX idx_arbeidsforhold_person ON arbeidsforhold(person_fnr);
CREATE INDEX idx_arbeidsforhold_org ON arbeidsforhold(arbeidsgiver_orgnr);
CREATE INDEX idx_arbeidsforhold_inntekt ON arbeidsforhold(aarlig_inntekt_nok);
CREATE INDEX idx_organisasjoner_status ON organisasjoner(status);

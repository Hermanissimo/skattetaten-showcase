package no.minitenor.api.feil;

import no.minitenor.core.kql.KqlParseUnntak;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalFeilhaandterer {

    @ExceptionHandler(KqlParseUnntak.class)
    public ProblemDetail haandterKqlFeil(KqlParseUnntak ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Ugyldig KQL-spoerring");
        pd.setProperty("posisjon", ex.posisjon());
        return pd;
    }

    @ExceptionHandler(RessursIkkeFunnetUnntak.class)
    public ProblemDetail haandterIkkeFunnet(RessursIkkeFunnetUnntak ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Ressurs ikke funnet");
        return pd;
    }

    @ExceptionHandler(DatabaseKapasitetUnntak.class)
    public ProblemDetail haandterKapasitet(DatabaseKapasitetUnntak ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Databasekapasitet naadd");
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail haandterValideringsfeil(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Ugyldig forespoerselsdata");
        pd.setTitle("Valideringsfeil");
        return pd;
    }
}

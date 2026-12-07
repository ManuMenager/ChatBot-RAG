package ar.edu.unq.epersgeist.exception;

import ar.edu.unq.epersgeist.controller.DTOs.response.ErrorResponse;
import ar.edu.unq.epersgeist.controller.excepciones.*;
import ar.edu.unq.epersgeist.modelo.excepciones.CostoInvalidoException;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituConectadoException;
import ar.edu.unq.epersgeist.controller.excepciones.MediumInvalidoException;
import ar.edu.unq.epersgeist.controller.excepciones.UbicacionInvalidaException;
import ar.edu.unq.epersgeist.modelo.excepciones.*;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituInvalidoException;
import ar.edu.unq.epersgeist.persistencia.excepciones.PersistenciaException;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoInvocableException;
import ar.edu.unq.epersgeist.servicios.excepciones.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EntidadNoEncontradaException.class)
    public ResponseEntity<ErrorResponse> handlerEntidadNoEncontrada(EntidadNoEncontradaException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), 404);
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(TipoEspirituInvalidoException.class)
    public ResponseEntity<ErrorResponse> handlerTipoEspirituInvalido(TipoEspirituInvalidoException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), 400);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EspirituInvalidoException.class)
    public ResponseEntity<ErrorResponse> handlerEspirituInvalido(EspirituInvalidoException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), 400);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EspirituDuplicadoException.class)
    public ResponseEntity<ErrorResponse> handlerEspirituDuplicado(EspirituDuplicadoException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), 400);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(ExorcistaSinAngelesException.class)
    public ResponseEntity<ErrorResponse> handlerExorcistaSinAngeles(ExorcistaSinAngelesException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({DistintaUbicacionException.class, EspirituConectadoException.class})
    public ResponseEntity<ErrorResponse> handlerErroresDeNegocio(RuntimeException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UbicacionInvalidaException.class)
    public ResponseEntity<ErrorResponse> handlerUbicacionInvalida(UbicacionInvalidaException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UbicacionNombreRepetidoException.class)
    public ResponseEntity<ErrorResponse> handlerUbicacionNombreRepetido(UbicacionNombreRepetidoException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), 400);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MediumInvalidoException.class)
    public ResponseEntity<ErrorResponse> handlerMediumInvalido(MediumInvalidoException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(SantuarioCorruptoException.class)
    public ResponseEntity<ErrorResponse> handlerSantuarioCorrupto(SantuarioCorruptoException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 404), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UbicacionNoEliminableException.class)
    public ResponseEntity<ErrorResponse> handlerUbicacionNoEliminable(UbicacionNoEliminableException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(PersistenciaException.class)
    public ResponseEntity<ErrorResponse> handlerPersistencia(Exception ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponse> handlerNullPointer(Exception ex) {
        return new ResponseEntity<>(new ErrorResponse("Algún campo del Request está mal escrito o es nulo", 400), HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(EspirituNoInvocableException.class)
    public ResponseEntity<ErrorResponse> handlerInvocacionInvalida(EspirituNoInvocableException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConexionYaExistenteException.class)
    public ResponseEntity<ErrorResponse> handlerConexionYaExistente(ConexionYaExistenteException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CostoInvalidoException.class)
    public ResponseEntity<ErrorResponse> handlerCostoInvalido(CostoInvalidoException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UmbralInvalidoException.class)
    public ResponseEntity<ErrorResponse> handlerUmbralInvalido(UmbralInvalidoException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UbicacionesNoConectadasException.class)
    public ResponseEntity<ErrorResponse> handlerUbicacionesNoConectadas(UbicacionesNoConectadasException ex) {
      return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UbicacionLejanaException.class)
    public ResponseEntity<ErrorResponse> handlerUbicacionLejana(UbicacionLejanaException ex){
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ManaInsuficienteException.class)
    public ResponseEntity<ErrorResponse> handlerManaInsuficiente(ManaInsuficienteException ex){
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HarmonicResultInvalidoException.class)
    public ResponseEntity<ErrorResponse> handlerHarmonicResultInvalido(HarmonicResultInvalidoException ex){
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConexionInvalidaException.class)
    public ResponseEntity<ErrorResponse> handlerConexionInvalida(ConexionInvalidaException ex){
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MovimientoInvalidoException.class)
    public ResponseEntity<ErrorResponse> handlerMovimientoInvalido(MovimientoInvalidoException ex){
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EspirituDominadoException.class)
    public ResponseEntity<ErrorResponse> handlerEspirituDominado(EspirituDominadoException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }
      
    @ExceptionHandler(EspirituMuyLejanoException.class)
    public ResponseEntity<ErrorResponse> handlerEspirituMuyLejano(EspirituMuyLejanoException ex){
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CoordenadaInvalidaException.class)
    public ResponseEntity<ErrorResponse> handlerCoordenadaInvalida(CoordenadaInvalidaException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DominacionInvalidaException.class)
    public ResponseEntity<ErrorResponse> handlerDominacionInvalida(DominacionInvalidaException ex) {
        return new ResponseEntity<>(new ErrorResponse(ex.getMessage(), 400), HttpStatus.BAD_REQUEST);
    }
}

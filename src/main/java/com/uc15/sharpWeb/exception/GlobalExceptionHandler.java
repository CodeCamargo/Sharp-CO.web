/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uc15.sharpWeb.exception;

import com.uc15.sharpWeb.exception.exceptionDTO.ErroDTO;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroDTO> tratarErro(Exception e){//Global
        System.out.println(e.getMessage());
        
        ErroDTO erro = new ErroDTO(
            "Ocorreu um erro inesperado. Tente novamente."
        );
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(erro);
    }
    
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroDTO> tratarNaoEncontrado(//Obj não encontrado
        NoResourceFoundException ex) {
        
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .contentType(MediaType.APPLICATION_JSON)
            .body(new ErroDTO(ex.getMessage()));
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroDTO> tratarValidacao(//validador automatico
        MethodArgumentNotValidException ex) {

        String mensagem = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
            .collect(Collectors.joining("; "));

        return ResponseEntity
            .badRequest()
            .body(new ErroDTO(mensagem));
        }
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErroDTO> tratarValidacao(ConstraintViolationException e) {//validadaor manual

    String mensagem = e.getConstraintViolations()
            .stream()
            .map(erro -> erro.getMessage())
            .collect(Collectors.joining(", "));

    ErroDTO erro = new ErroDTO(mensagem);

    return ResponseEntity
            .badRequest()
            .body(erro);
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroDTO> tratarResponseStatus(ResponseStatusException e){

    return ResponseEntity
            .status(e.getStatusCode())
            .body(new ErroDTO(e.getReason()));
    }
        
    
}

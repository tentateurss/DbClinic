package ru.tentateursss.medicalservice.errorhandler;

import feign.FeignException;
import feign.RetryableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import ru.tentateursss.shared.exception.ConflictException;
import ru.tentateursss.shared.exception.DateTimeConflict;
import ru.tentateursss.shared.exception.NotFoundException;
import ru.tentateursss.shared.exception.ValidateException;
import ru.tentateursss.shared.error.Error;

import java.sql.SQLException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Error handleNotFound(NotFoundException e) {
        log.warn("Не найдено: {}", e.getMessage());
        return new Error("Не найдено: " + e.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Error handleConflict(ConflictException e) {
        log.warn("Конфликт: {}", e.getMessage());
        return new Error("Конфликт: " + e.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(DateTimeConflict.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Error handleDateTimeConflict(DateTimeConflict e) {
        log.warn("Конфликт даты: {}", e.getMessage());
        return new Error("Конфликт даты: " + e.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ValidateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Error handleValidation(ValidateException e) {
        log.warn("Ошибка валидации: {}", e.getMessage());
        return new Error("Ошибка валидации: " + e.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Error handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        log.warn("Ошибка валидации: {}", message);
        return new Error("Ошибка валидации: " + message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Error handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("Неверный формат запроса");
        return new Error("Неверный формат запроса", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Error handleGeneral(Exception e) {
        log.error("Внутренняя ошибка сервера. Тип: {}", e.getClass().getName());

        return new Error("Внутренняя ошибка сервера", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Error> handleFeignException(FeignException e) {

        log.error("Ошибка взаимодействия с Clinic Service. Статус: {}, тип: {}", e.status(), e.getClass().getSimpleName());

        if (e instanceof RetryableException || e.status() == 503) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Error(
                    "Сервис клиник временно недоступен",
                    HttpStatus.SERVICE_UNAVAILABLE));
        }

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new Error(
                "Ошибка взаимодействия с сервисом клиник",
                HttpStatus.BAD_GATEWAY));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Error> handleDataIntegrityViolation(DataIntegrityViolationException e) {

        Throwable cause = e.getMostSpecificCause();

        if (cause instanceof SQLException sqlException && "23505".equals(sqlException.getSQLState())) {

            log.warn("Нарушение уникальности данных пациента");

            return ResponseEntity.status(HttpStatus.CONFLICT).body(new Error(
                    "Пациент с такими данными уже существует",
                    HttpStatus.CONFLICT));
        }

        log.error("Нарушение целостности данных пациента");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new Error(
                "Ошибка сохранения данных пациента",
                HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Error handleNoResourceFound(NoResourceFoundException e) {
        return new Error(
                "Запрашиваемый ресурс не найден",
                HttpStatus.NOT_FOUND);
    }
}

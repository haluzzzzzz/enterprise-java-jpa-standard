package sample.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import sample.service.InvalidInterval;

@RestControllerAdvice(assignableTypes = MetricController.class)
public class MetricErrors {
    @ExceptionHandler(InvalidInterval.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    void invalidInterval() {}
}

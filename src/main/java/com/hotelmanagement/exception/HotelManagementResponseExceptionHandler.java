package com.hotelmanagement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Global exception handler for handling custom exceptions and validation errors.
 */
@ControllerAdvice
public class HotelManagementResponseExceptionHandler {

    /**
     * Handles custom exceptions thrown by the application.
     *
     * @param e The custom exception to handle.
     * @return A ResponseEntity containing the error details and appropriate HTTP status.
     */
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<HotelManagementResponse> handleCustomException(CustomException e) {
        HotelManagementResponse errorResponse = new HotelManagementResponse(e.getCode(), e.getMessage());

        // Determine HTTP status based on the error code
        HttpStatus httpStatus = switch (e.getCode()) {
            case "UPDTFAILS", "DLTFAILS", "GETALLFAILS", "GETFAILS" -> HttpStatus.NOT_FOUND;
            case "ADDFAILS" -> HttpStatus.CONFLICT;
            case "BADREQUEST", "INVALID_ID_FORMAT" -> HttpStatus.BAD_REQUEST;
            case "POSTSUCCESS" -> HttpStatus.CREATED;
            case "UPDATESUCCESS", "DELETESUCCESS" -> HttpStatus.OK;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };

        return new ResponseEntity<>(errorResponse, httpStatus);
    }

    /**
     * Handles validation exceptions thrown by the application.
     *
     * @param ex The validation exception to handle.
     * @return A ResponseEntity containing the error details and HTTP status BAD_REQUEST.
     */
    @ExceptionHandler({HandlerMethodValidationException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<HotelManagementResponse> handleValidationExceptions(Exception ex) {
        HotelManagementResponse errorResponse = new HotelManagementResponse("INVALID_INPUT", "Invalid input: Please check your input values");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
}

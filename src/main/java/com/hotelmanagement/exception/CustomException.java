package com.hotelmanagement.exception;

/**
 * CustomException is a user-defined exception class to encapsulate error codes and messages.
 */
public class CustomException extends Exception {
    private String code;
    private String message;

    /**
     * Constructs a new CustomException with the specified code and message.
     *
     * @param code    The error code representing the type of error.
     * @param message A descriptive message about the error.
     */
    public CustomException(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * Gets the error code associated with this exception.
     *
     * @return The error code.
     */
    public String getCode() {
        return code;
    }

    /**
     * Sets the error code for this exception.
     *
     * @param code The error code to set.
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Gets the error message associated with this exception.
     *
     * @return The error message.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the error message for this exception.
     *
     * @param message The error message to set.
     */
    public void setMessage(String message) {
        this.message = message;
    }
}

package com.hotelmanagement.exception;

/**
 * HotelManagementResponse is a class used to represent the structure of the error response.
 */
public class HotelManagementResponse {
    private String code;
    private String message;

    /**
     * Constructs a new HotelManagementResponse with the specified code and message.
     *
     * @param code    The response code.
     * @param message The response message.
     */
    public HotelManagementResponse(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * Gets the response code.
     *
     * @return The response code.
     */
    public String getCode() {
        return code;
    }

    /**
     * Sets the response code.
     *
     * @param code The response code to set.
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Gets the response message.
     *
     * @return The response message.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the response message.
     *
     * @param message The response message to set.
     */
    public void setMessage(String message) {
        this.message = message;
    }
}

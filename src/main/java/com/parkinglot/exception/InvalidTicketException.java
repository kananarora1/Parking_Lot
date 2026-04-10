package com.parkinglot.exception;

public class InvalidTicketException extends RuntimeException {
    public InvalidTicketException(String ticketId) {
        super("Ticket invalid or already exited. ID: " + ticketId);
    }
}

package com.example.demo.service;

public class InvalidEmployeeQueryException extends RuntimeException {

    public InvalidEmployeeQueryException(String message) {
        super(message);
    }
}

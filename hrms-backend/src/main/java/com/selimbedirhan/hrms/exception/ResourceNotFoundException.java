package com.selimbedirhan.hrms.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {   //bir sınıf bir kaynak veritabaninda bulunmadiginda
        super(message);
    }
}

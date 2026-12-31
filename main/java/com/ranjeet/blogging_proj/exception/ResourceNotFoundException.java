package com.ranjeet.blogging_proj.exception;

public class ResourceNotFoundException extends RuntimeException  {

    public ResourceNotFoundException(String message){
        super(message);
    }
}

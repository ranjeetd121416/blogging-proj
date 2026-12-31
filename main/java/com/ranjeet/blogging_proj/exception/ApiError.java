package com.ranjeet.blogging_proj.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.*;

@AllArgsConstructor
@Getter
public class ApiError {

    private LocalDateTime timestamp;

    private int status;


    private String message;

    private Map<String,String> errors;
}

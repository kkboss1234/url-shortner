package com.example.url_shortner.error;

public class CodeAlreadyTakenException extends RuntimeException{
    public CodeAlreadyTakenException(String code){
        super("Code '"+code+"' is already taken");
    }
}

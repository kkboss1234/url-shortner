package com.example.url_shortner.error;

public class CodeGenerationFailedException extends RuntimeException{
    public CodeGenerationFailedException(){
        super("Failed to generate a unique short code after several attempts");
    }
}

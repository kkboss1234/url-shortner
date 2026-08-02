package com.example.url_shortner.error;

public class ShortUrlNotFoundException extends RuntimeException{
    public ShortUrlNotFoundException(String code){
        super("Short URL '"+code+"' not found");
    }
}

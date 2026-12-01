package com.attraction.exception;

public class LoginErrorException extends BaseException{
    public LoginErrorException(){}
    public LoginErrorException(String msg){
        super(msg);
    }
}

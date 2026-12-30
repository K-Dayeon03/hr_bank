package com.codeit.hr_bank.global.exception;
//찾는 게 없을 때 던지는 예외 -> 핸들러가 404로 바꿔준다.
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message); //부모에게 메세지를 맡긴다. e.getMessage()로 꺼낼수있다.
    }
}

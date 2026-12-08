package com.codeit.hr_bank.global.exception;

import java.time.LocalDateTime;

//에러가 났을 떄 손님에게 돌려줄 응답 모양
public record ErrorResponse (
        int status, //상태코드(예: 400)
        String message, //무엇이 잘못됐는지(예: "이미 존재하는 부서 이름입니다.")
        LocalDateTime timestamp //언제 났는지
){}
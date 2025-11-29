package com.zixishi.server.dto;

import lombok.Data;

@Data
public class StudentLoginRequest {

    private String studentNo;
    private String password;
}

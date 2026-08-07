package com.codewithmosh.store.dto;

import lombok.Data;

@Data
public class ChangePassReq {
    public String oldPassword;
    public String newPassword;
}

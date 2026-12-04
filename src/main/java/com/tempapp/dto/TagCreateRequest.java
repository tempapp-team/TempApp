package com.tempapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TagCreateRequest {

    @NotBlank(message = "Название тега обязательно")
    @Size(max = 50, message = "Название тега не должно превышать 50 символов")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
package com.tempapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChecklistCreateRequest {

    @NotBlank(message = "Название чек-листа обязательно")
    @Size(max = 255, message = "Название не должно превышать 255 символов")
    private String title;

    private Integer position;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }
}
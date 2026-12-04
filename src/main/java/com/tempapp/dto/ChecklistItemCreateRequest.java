package com.tempapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChecklistItemCreateRequest {

    @NotBlank(message = "Текст элемента обязателен")
    @Size(max = 500, message = "Текст не должен превышать 500 символов")
    private String content;

    private Integer position;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }
}
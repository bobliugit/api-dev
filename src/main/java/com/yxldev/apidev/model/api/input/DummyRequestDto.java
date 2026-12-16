package com.yxldev.apidev.model.api.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DummyRequestDto {

    @NotBlank(message = "name must not be blank")
    private String name;
}
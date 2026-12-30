package com.openclassrooms.api.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;

public record EmployeeRequest(
    @NotBlank @Size(max=250) String firstName,
    @NotBlank @Size(max=250) String lastName,
    @NotBlank @Email @Size(max=250) String email,
    @NotBlank(groups=Create.class) @Size(min=12, max=128) String password
) {
    public interface Create extends Default {}

    @Override public String toString() { return "EmployeeRequest[redacted]"; }
}

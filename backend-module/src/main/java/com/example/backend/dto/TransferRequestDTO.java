package com.example.backend.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para requisições de transferência entre benefícios.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequestDTO {

    @NotNull(message = "ID do benefício de origem é obrigatório")
    @Positive(message = "ID do benefício de origem deve ser positivo")
    private Long fromId;

    @NotNull(message = "ID do benefício de destino é obrigatório")
    @Positive(message = "ID do benefício de destino deve ser positivo")
    private Long toId;

    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
    @Digits(integer = 13, fraction = 2, message = "Valor deve ter no máximo 13 dígitos inteiros e 2 decimais")
    private BigDecimal amount;
}

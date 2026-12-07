package br.com.barberdesk.model;

import java.math.BigDecimal;

public record ItemRelatorio(String rotulo, long quantidade, BigDecimal valor) {
}

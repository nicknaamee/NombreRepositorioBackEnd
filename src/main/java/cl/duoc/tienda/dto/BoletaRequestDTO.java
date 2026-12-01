package cl.duoc.tienda.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * DTO de entrada para crear una boleta/orden de compra en POST /api/v1/ordenes o /api/v1/boletas.
 * Acepta tanto "lineas" + "pagoSimulado" (FinalizarCompra.jsx) como "detalles" (Swagger/REST).
 */
public class BoletaRequestDTO {

    @NotEmpty(message = "El carrito no puede estar vacio.")
    @Valid
    @JsonAlias("detalles")
    private List<BoletaItemRequestDTO> lineas;

    private Boolean pagoSimulado = true;

    public List<BoletaItemRequestDTO> getLineas() {
        return lineas;
    }

    public void setLineas(List<BoletaItemRequestDTO> lineas) {
        this.lineas = lineas;
    }

    public Boolean getPagoSimulado() {
        return pagoSimulado;
    }

    public void setPagoSimulado(Boolean pagoSimulado) {
        this.pagoSimulado = pagoSimulado;
    }
}

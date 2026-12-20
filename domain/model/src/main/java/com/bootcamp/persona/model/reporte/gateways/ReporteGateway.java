package com.bootcamp.persona.model.reporte.gateways;

import reactor.core.publisher.Mono;

public interface ReporteGateway {
    // Informa el total de personas inscritas en el bootcamp para su reporte
    Mono<Void> actualizarPersonas(Long idBootcamp, int cantidadPersonas);
}

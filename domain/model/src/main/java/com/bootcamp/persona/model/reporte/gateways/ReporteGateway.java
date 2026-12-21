package com.bootcamp.persona.model.reporte.gateways;

import reactor.core.publisher.Mono;

public interface ReporteGateway {
    Mono<Void> actualizarPersonas(Long idBootcamp, int cantidadPersonas);
}

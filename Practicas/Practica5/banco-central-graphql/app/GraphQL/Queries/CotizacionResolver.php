<?php

namespace App\GraphQL\Queries;

use App\Models\Cotizacion;
use Exception;

class CotizacionResolver {
    public function obtener($_, array $args) {
        $fecha = $args['fecha'];
        
        $cotizacion = Cotizacion::where('fecha', $fecha)->first();

        if (!$cotizacion) {
            throw new Exception("No se encontró la cotización para la fecha solicitada: {$fecha}");
        }

        return $cotizacion;
    }
}
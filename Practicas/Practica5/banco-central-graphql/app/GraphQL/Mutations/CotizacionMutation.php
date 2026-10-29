<?php
namespace App\GraphQL\Mutations;
use App\Models\Cotizacion;
use Exception;
class CotizacionMutation{
    public function registrar($_, array $args){
        $fecha=$args['fecha'];
        $cotizacion=$args['cotizacion'];
        $existente = Cotizacion::where('fecha', $fecha)->first();
        if($existente){
            throw new Exception("Ya existe una cotización registrada para la fecha {$fecha}");    
        }
        return Cotizacion::create([
            'fecha'=>$fecha,
            'cotizacion'=>$monto,
            'cotizacion_oficial'=>6.97
        ]);
    }
}
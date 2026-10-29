<?php

namespace Database\Seeders;

use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;
use App\Models\Cotizacion; // <--- 1. Importante: Importar el modelo

class CotizacionSeeder extends Seeder
{
    /**
     * Run the database seeds.
     */
    public function run(): void
    {
        $datos = [
            ['fecha' => '2025-04-04', 'cotizacion' => 7.02, 'cotizacion_oficial' => 6.97],
            ['fecha' => '2025-04-05', 'cotizacion' => 7.05, 'cotizacion_oficial' => 6.97],
            ['fecha' => '2025-04-06', 'cotizacion' => 7.10, 'cotizacion_oficial' => 6.97],
            ['fecha' => '2025-04-07', 'cotizacion' => 8.20, 'cotizacion_oficial' => 6.97],
            ['fecha' => '2025-04-08', 'cotizacion' => 8.30, 'cotizacion_oficial' => 6.97],
            ['fecha' => '2025-04-09', 'cotizacion' => 8.40, 'cotizacion_oficial' => 6.97],
            ['fecha' => '2025-04-10', 'cotizacion' => 8.70, 'cotizacion_oficial' => 6.97],
            ['fecha' => '2025-04-11', 'cotizacion' => 9.00, 'cotizacion_oficial' => 6.97],
            ['fecha' => '2025-04-12', 'cotizacion' => 9.20, 'cotizacion_oficial' => 6.97],
        ];

        foreach ($datos as $item) {
            Cotizacion::updateOrCreate(['fecha' => $item['fecha']], $item);
        }
    }
}
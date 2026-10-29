<?php
namespace Database\Seeders;

use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder {
    public function run(): void {
        // Asegúrate de que esta línea esté presente y descomentada:
        $this->call(CotizacionSeeder::class);
    }
}

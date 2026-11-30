<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::create('recetas', function (Blueprint $table) {
            $table->id();
            $table->string('codigo');
            $table->string('nombre_paciente');
            $table->string('ci_paciente');
            $table->date('fecha');
            $table->string('diagnostico');
            $table->string('medicamento_prescrito');
            $table->enum('estado', ['emitida', 'vendida'])->default('emitida');
            $table->timestamps();
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('recetas');
    }
};

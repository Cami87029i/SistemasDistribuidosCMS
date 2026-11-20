<?php

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;

Route::get('/user', function (Request $request) {
    return $request->user();
})->middleware('auth:sanctum');
Route::get('/multas', [MultaController::class, 'index']);
Route::get('/multas/{codigo}', [MultaController::class, 'show']);
Route::post('/multas', [MultaController::class, 'store']);
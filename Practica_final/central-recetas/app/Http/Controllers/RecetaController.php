<?php

namespace App\Http\Controllers;

use App\Models\Receta;
use Illuminate\Http\Request;

class RecetaController extends Controller
{
    /**
     * Display a listing of the resource.
     */
    public function index()
    {
        return response()->json([Receta::all()],200);
    }

    /**
     * Store a newly created resource in storage.
     */
    public function store(Request $request)
    {
        $datos= $request->validate([
            'codigo'=>'required|string',
            'datos_paciente'=>'required|string',
            'fecha'=>'required|date',
            'diagnostico'=>'required|string',
            'medicamento'=>'required|string'
            ]);
        $datos['codigo']= strtoupper(Str::random(8));
        $datos['estado']= 'emitida';
        $receta= Receta::create($datos);
        return response()->json(['mensaje'=>'receta recibida', 'receta'=>$datos],201);
    }

    /**
     * Display the specified resource.
     */
    public function show(Receta $receta)
    {
        $receta=Receta::where('codigo', $codigo)->first();
        if(!receta){
            return response()->json(['error'=> 'No existe la receta'], 404);
        }
        return response()->json($receta, 200);
    }

    /**
     * Update the specified resource in storage.
     */
    public function update(Request $request, Receta $receta)
    {
        //
    }

    /**
     * Remove the specified resource from storage.
     */
    public function destroy(Receta $receta)
    {
        //
    }
}

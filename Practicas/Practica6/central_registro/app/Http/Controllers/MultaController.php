<?php

namespace App\Http\Controllers;

use App\Models\Multa;
use Illuminate\Http\Request;

class MultaController extends Controller
{
    /**
     * Display a listing of the resource.
     */
    public function index()
    {
        if ($request->has('ci')) {
            $multas = Multa::where('ci_conductor', $request->ci)->get();
            return response()->json($multas, 200);
        }
        return response()->json(Multa::all(), 200);
    }
    public function show($codigo)
    {
        $multa = Multa::find($codigo);

        if (!$multa) {
            return response()->json(['mensaje' => 'Boleta no encontrada'], 404);
        }

        return response()->json($multa, 200);
    }
    /**
     * Store a newly created resource in storage.
     */
    public function store(Request $request)
    {
        $datos = $request->validate([
            'codigo' => 'required|string|unique:multas,codigo',
            'ci_conductor' => 'required|string',
            'nombre_conductor' => 'required|string',
            'fecha' => 'required|date',
            'tipo_infraccion' => 'required|string',
            'lugar' => 'required|string',
            'monto' => 'required|numeric'
        ]);

        $datos['estado'] = 'pendiente';
        $multa = Multa::create($datos);

        return response()->json([
            'mensaje' => 'Boleta registrada correctamente',
            'multa' => $multa
        ], 201);
    }
}

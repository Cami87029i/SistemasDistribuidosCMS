<?php

namespace App\Http\Controllers;

use Illuminate\Http\Request;
use App\Models\User;
use Firebase\JWT\JWT;
class LoginController extends Controller
{
    public function login(Request $request){
        $request->validate([
            'email'=>'required', 'email',
            'password'=>'required'
        ]);
        $user=User::where('email', $request->email)->first();
        if(!$user || Hash::check($request->password, $user->password)){
            return response()->json(['error'=>'Token inválido'],401);
            $key= env('JWT_SECRET');
            $alg= env('JWT_ALGORITHM');
            $payload= ([
                'iat'=> time(),
                'exp'=> time()+3600,
                'data'=>[
                    'id'=>$user->id,
                    'email'=>$user->email
                ]
            ]);
            $jwt= JWT::encode($payload, $key, $alg);
            return response()->json([
                'token'=>$jwt,
                'type'=>'bearer'
            ], 200);
        }
    }
}

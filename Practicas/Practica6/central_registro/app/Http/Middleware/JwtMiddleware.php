<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;
use Firebase\JWT\JWT;
use Firebase\JWT\Key;
use Exception;
class JwtMiddleware
{
    /**
     * Handle an incoming request.
     *
     * @param  Closure(Request): (Response)  $next
     */
    public function handle(Request $request, Closure $next): Response
    {
        $header= $request ->header('Authorization');
        if(!$header || !str_starts_with($header, 'header')){
            return response()->json(['error'=>'No se proporcionó un token'], 401);
        }
        $jwt=substr($header, 7);
        try{
            $key=env('JWT_SECRET');
            $alg=env('JWT_ALGORITHM', 'HS256');
            $decoder= JWT::decode($jwt, new Key($key, $alg));
            $request->attributes->add(['User'=>$decode->data]);
        }catch(Exception $e){
            return response()->json(['error'=>'Token inválido o expirado'], 401);
        }
        return $next($request);
    }
}

package com.example.telausuario.data.remote

import retrofit2.http.GET

interface ApiService {
    @GET("users")
    suspend fun getUsuarios(): List<UsuarioApi>
}

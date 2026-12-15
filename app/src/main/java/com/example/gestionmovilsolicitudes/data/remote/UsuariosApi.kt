package com.example.gestionmovilsolicitudes.data.remote

import com.example.gestionmovilsolicitudes.model.Perfil
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints del microservicio de usuarios (Spring Boot, puerto 8081). */
interface UsuariosApi {

    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): UsuarioDto

    @POST("api/auth/registro")
    suspend fun registro(@Body datos: RegistroRequest): UsuarioDto

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperarRequest): CodigoRecuperacionDto

    @POST("api/auth/restablecer")
    suspend fun restablecer(@Body datos: RestablecerRequest)

    @PUT("api/auth/perfil/{id}")
    suspend fun perfil(@Path("id") id: Long, @Body datos: PerfilRequest): UsuarioDto

    @GET("api/usuarios")
    suspend fun usuarios(@Query("perfil") perfil: Perfil? = null): List<UsuarioDto>

    @GET("api/clientes")
    suspend fun clientes(): List<ClienteDto>
}

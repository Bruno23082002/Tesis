package py.edu.nihongakko.pasantias.api;

import retrofit2.Call;
import retrofit2.http.*;
import java.util.Map;

public interface ApiService {

    // ── Login / Logout ─────────────────────────────────────────────────────────

    @POST("api/v1/login")
    Call<LoginResponse> login(@Body Map<String, String> credentials);

    @POST("api/v1/logout")
    Call<SimpleResponse> logout(@Header("X-Auth-Token") String token);

    @GET("api/v1/ping")
    Call<PingResponse> ping();

    // ── Dashboard ──────────────────────────────────────────────────────────────

    @GET("api/v1/dashboard")
    Call<DashboardResponse> getDashboard(@Header("X-Auth-Token") String token);

    // ── Historial ─────────────────────────────────────────────────────────────

    @GET("api/v1/historial")
    Call<HistorialResponse> getHistorial(@Header("X-Auth-Token") String token);

    // ── QR ────────────────────────────────────────────────────────────────────

    @POST("api/v1/qr/scan")
    Call<QrScanResponse> scanQr(
        @Header("X-Auth-Token") String token,
        @Body Map<String, String> body
    );

    // ── Perfil ────────────────────────────────────────────────────────────────

    @GET("api/v1/perfil")
    Call<PerfilResponse> getPerfil(@Header("X-Auth-Token") String token);

    @POST("api/v1/perfil/password")
    Call<SimpleResponse> cambiarPassword(
        @Header("X-Auth-Token") String token,
        @Body Map<String, String> body
    );

    @POST("api/v1/perfil/email")
    Call<SimpleResponse> cambiarEmail(
        @Header("X-Auth-Token") String token,
        @Body Map<String, String> body
    );
}

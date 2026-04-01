package py.edu.nihongakko.pasantias.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import py.edu.nihongakko.pasantias.R;
import py.edu.nihongakko.pasantias.api.*;
import py.edu.nihongakko.pasantias.util.SessionManager;
import py.edu.nihongakko.pasantias.util.NetworkUtils;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private SessionManager session;
    private EditText etLogin, etPassword, etServer;
    private Button btnLogin;
    private ProgressBar progressBar;
    private TextView tvError, tvOffline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        session = new SessionManager(this);

        // Si ya hay sesión, ir directo a MainActivity
        if (session.isLoggedIn() && session.hasServerUrl()) {
            startMain();
            return;
        }

        etLogin    = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        etServer   = findViewById(R.id.etServer);
        btnLogin   = findViewById(R.id.btnLogin);
        progressBar= findViewById(R.id.progressBar);
        tvError    = findViewById(R.id.tvError);
        tvOffline  = findViewById(R.id.tvOffline);

        // Pre-rellenar server URL si ya fue configurada
        if (session.hasServerUrl()) {
            etServer.setText(session.getServerUrl());
        }

        btnLogin.setOnClickListener(v -> doLogin());

        // Botón de ayuda para descubrir servidor
        TextView tvHelp = findViewById(R.id.tvHelp);
        tvHelp.setOnClickListener(v ->
            Toast.makeText(this,
                "Ejecutá app_movil.py en la PC del sistema.\n" +
                "La consola mostrará la IP, ej:\n" +
                "http://192.168.1.5:5000",
                Toast.LENGTH_LONG).show());
    }

    private void doLogin() {
        String login    = etLogin.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String server   = etServer.getText().toString().trim();

        if (login.isEmpty() || password.isEmpty()) {
            showError("Ingresá tu cédula y contraseña.");
            return;
        }
        if (server.isEmpty()) {
            showError("Ingresá la dirección del servidor.");
            return;
        }

        // Normalizar URL
        if (!server.startsWith("http")) server = "http://" + server;
        if (!server.endsWith("/"))      server  = server + "/";

        session.setServerUrl(server);

        setLoading(true);
        tvError.setVisibility(View.GONE);

        Map<String, String> body = new HashMap<>();
        body.put("login",    login);
        body.put("password", password);

        ApiService api = RetrofitClient.getInstance(server).getApiService();
        api.login(body).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> resp) {
                setLoading(false);
                if (resp.isSuccessful() && resp.body() != null) {
                    LoginResponse r = resp.body();
                    if (r.error != null) {
                        showError(r.error);
                    } else if (r.token != null && r.usuario != null) {
                        session.saveSession(
                            r.token,
                            r.usuario.id,
                            r.usuario.nombre,
                            r.usuario.apellido,
                            r.usuario.cedula,
                            r.usuario.email   != null ? r.usuario.email   : "",
                            r.usuario.carrera != null ? r.usuario.carrera : "",
                            r.usuario.semestre!= null ? r.usuario.semestre: ""
                        );
                        startMain();
                    } else {
                        showError("Error de autenticación. Verificá tus datos.");
                    }
                } else {
                    showError("Error del servidor (" + resp.code() + "). Verificá tus datos.");
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                setLoading(false);
                showError("No se pudo conectar al servidor.\n" +
                          "Verificá la dirección y que app_movil.py esté corriendo.\n" +
                          "(" + t.getMessage() + ")");
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        btnLogin.setText(loading ? "Conectando..." : "Ingresar");
    }

    private void showError(String msg) {
        tvError.setText(msg);
        tvError.setVisibility(View.VISIBLE);
    }

    private void startMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}

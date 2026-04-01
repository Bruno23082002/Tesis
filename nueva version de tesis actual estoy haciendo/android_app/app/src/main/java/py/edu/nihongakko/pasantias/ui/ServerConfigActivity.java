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

public class ServerConfigActivity extends AppCompatActivity {

    private SessionManager session;
    private EditText etUrl;
    private Button btnGuardar, btnProbar;
    private TextView tvStatus;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Layout simple embebido
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 64, 48, 48);
        root.setBackgroundColor(0xFF1E2A3A);

        session = new SessionManager(this);

        TextView title = new TextView(this);
        title.setText("Configurar Servidor");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(20); title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0,0,0,8);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Ingresá la dirección IP y puerto donde corre app_movil.py");
        subtitle.setTextColor(0xFF6B8DA8); subtitle.setTextSize(13);
        subtitle.setPadding(0,0,0,24);
        root.addView(subtitle);

        TextView lbl = new TextView(this);
        lbl.setText("Dirección del servidor");
        lbl.setTextColor(0xFFA8C0D8); lbl.setTextSize(12);
        root.addView(lbl);

        etUrl = new EditText(this);
        etUrl.setHint("Ej: 192.168.1.5:5000");
        etUrl.setTextColor(0xFFFFFFFF);
        etUrl.setHintTextColor(0xFF6B8DA8);
        etUrl.setBackgroundColor(0xFF1A2A3A);
        etUrl.setPadding(16,12,16,12);
        etUrl.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_URI);
        if (session.hasServerUrl()) etUrl.setText(session.getServerUrl());
        root.addView(etUrl);

        tvStatus = new TextView(this);
        tvStatus.setTextSize(12);
        tvStatus.setPadding(0,8,0,0);
        tvStatus.setVisibility(View.GONE);
        root.addView(tvStatus);

        progress = new ProgressBar(this);
        progress.setVisibility(View.GONE);
        root.addView(progress);

        btnProbar = new Button(this);
        btnProbar.setText("Probar conexión");
        btnProbar.setBackgroundColor(0xFF253447);
        btnProbar.setTextColor(0xFFA8C0D8);
        btnProbar.setOnClickListener(v -> probarConexion());
        root.addView(btnProbar);

        btnGuardar = new Button(this);
        btnGuardar.setText("Guardar y continuar");
        btnGuardar.setBackgroundColor(0xFF3B82F6);
        btnGuardar.setTextColor(0xFFFFFFFF);
        btnGuardar.setPadding(0, 0, 0, 0);
        btnGuardar.setOnClickListener(v -> guardarYContinuar());
        root.addView(btnGuardar);

        setContentView(root);
    }

    private void probarConexion() {
        String url = normalizar(etUrl.getText().toString().trim());
        if (url.isEmpty()) { showStatus("Ingresá la dirección.", false); return; }
        progress.setVisibility(View.VISIBLE);
        tvStatus.setVisibility(View.GONE);
        RetrofitClient.getInstance(url).getApiService().ping()
            .enqueue(new Callback<PingResponse>() {
                @Override public void onResponse(Call<PingResponse> c, Response<PingResponse> r) {
                    progress.setVisibility(View.GONE);
                    if (r.isSuccessful() && r.body() != null && r.body().ok) {
                        showStatus("✔ Conexión exitosa con el servidor UNG.", true);
                    } else showStatus("Servidor respondió con error.", false);
                }
                @Override public void onFailure(Call<PingResponse> c, Throwable t) {
                    progress.setVisibility(View.GONE);
                    showStatus("✕ No se pudo conectar: " + t.getMessage(), false);
                }
            });
    }

    private void guardarYContinuar() {
        String url = normalizar(etUrl.getText().toString().trim());
        if (url.isEmpty()) { showStatus("Ingresá la dirección.", false); return; }
        session.setServerUrl(url);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private String normalizar(String url) {
        if (url.isEmpty()) return "";
        if (!url.startsWith("http")) url = "http://" + url;
        if (!url.endsWith("/"))      url = url + "/";
        return url;
    }

    private void showStatus(String msg, boolean ok) {
        tvStatus.setText(msg);
        tvStatus.setTextColor(ok ? 0xFF22C55E : 0xFFEF4444);
        tvStatus.setVisibility(View.VISIBLE);
    }
}

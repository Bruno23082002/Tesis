package py.edu.nihongakko.pasantias.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanIntentResult;
import com.journeyapps.barcodescanner.ScanOptions;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import py.edu.nihongakko.pasantias.R;
import py.edu.nihongakko.pasantias.api.*;
import py.edu.nihongakko.pasantias.util.SessionManager;
import py.edu.nihongakko.pasantias.util.NetworkUtils;

import java.util.HashMap;
import java.util.Map;

public class QrScanFragment extends Fragment {

    private SessionManager session;
    private TextView tvEstado, tvToken, tvResultado, tvRedInfo;
    private EditText etTokenManual;
    private Button btnEscanear, btnEnviar;
    private ProgressBar progressBar;
    private LinearLayout llResultado;
    private String tokenEscaneado = "";

    // Launcher para escaneo QR con ZXing
    private final ActivityResultLauncher<ScanOptions> qrLauncher =
        registerForActivityResult(new ScanContract(), result -> {
            if (result.getContents() != null) {
                tokenEscaneado = result.getContents().trim();
                etTokenManual.setText(tokenEscaneado);
                tvToken.setText("Token leído: " + tokenEscaneado.substring(0, Math.min(20, tokenEscaneado.length())) + "...");
                tvToken.setVisibility(View.VISIBLE);
                // Auto-enviar si hay red
                if (NetworkUtils.isConnected(requireContext())) {
                    procesarToken(tokenEscaneado);
                } else {
                    mostrarError("Sin conexión al servidor. Conectate a la red institucional para registrar asistencia.");
                }
            }
        });

    // Launcher para permiso de cámara
    private final ActivityResultLauncher<String> cameraPermLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) abrirCamara();
            else mostrarError("Se necesita permiso de cámara para escanear QR.");
        });

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                              @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_qr, container, false);

        session       = new SessionManager(requireContext());
        tvEstado      = v.findViewById(R.id.tvEstadoRed);
        tvToken       = v.findViewById(R.id.tvTokenLeido);
        tvResultado   = v.findViewById(R.id.tvResultadoQR);
        tvRedInfo     = v.findViewById(R.id.tvRedInfo);
        etTokenManual = v.findViewById(R.id.etTokenManual);
        btnEscanear   = v.findViewById(R.id.btnEscanear);
        btnEnviar     = v.findViewById(R.id.btnEnviarToken);
        progressBar   = v.findViewById(R.id.progressQR);
        llResultado   = v.findViewById(R.id.llResultado);

        actualizarEstadoRed();

        btnEscanear.setOnClickListener(btn -> {
            actualizarEstadoRed();
            if (!NetworkUtils.isConnected(requireContext())) {
                mostrarError(
                    "⚠ Sin conexión a la red institucional.\n\n" +
                    "Para registrar asistencia por QR necesitás estar conectado " +
                    "a la red WiFi de la universidad.\n\n" +
                    "Esto evita que el código QR circule fuera del campus.");
                return;
            }
            pedirCamaraYEscanear();
        });

        btnEnviar.setOnClickListener(btn -> {
            String token = etTokenManual.getText().toString().trim();
            if (token.isEmpty()) {
                mostrarError("Pegá o escribí el token del QR.");
                return;
            }
            if (!NetworkUtils.isConnected(requireContext())) {
                mostrarError("Sin conexión. Conectate a la red institucional.");
                return;
            }
            procesarToken(token);
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        actualizarEstadoRed();
    }

    private void actualizarEstadoRed() {
        boolean online  = NetworkUtils.isConnected(requireContext());
        boolean onWifi  = NetworkUtils.isOnWifi(requireContext());
        String  ip      = onWifi ? NetworkUtils.getWifiIpAddress(requireContext()) : "";

        if (online && onWifi) {
            tvEstado.setText("🟢  En red WiFi — podés escanear QR");
            tvEstado.setBackgroundColor(0xFF0D3321);
            tvEstado.setTextColor(0xFF22C55E);
            tvRedInfo.setText("Tu IP: " + ip);
            tvRedInfo.setVisibility(View.VISIBLE);
            btnEscanear.setEnabled(true);
            btnEscanear.setAlpha(1.0f);
        } else if (online) {
            tvEstado.setText("🟡  Conectado pero no por WiFi");
            tvEstado.setBackgroundColor(0xFF2D1B00);
            tvEstado.setTextColor(0xFFF59E0B);
            tvRedInfo.setText("El servidor puede rechazar el escaneo si requiere red institucional.");
            tvRedInfo.setVisibility(View.VISIBLE);
            btnEscanear.setEnabled(true);
            btnEscanear.setAlpha(0.8f);
        } else {
            tvEstado.setText("🔴  Sin conexión — el escaneo QR no está disponible");
            tvEstado.setBackgroundColor(0xFF3D0000);
            tvEstado.setTextColor(0xFFEF4444);
            tvRedInfo.setVisibility(View.GONE);
            btnEscanear.setEnabled(false);
            btnEscanear.setAlpha(0.4f);
        }
    }

    private void pedirCamaraYEscanear() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            abrirCamara();
        } else {
            cameraPermLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void abrirCamara() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Apuntá la cámara al código QR del evento");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        options.setBarcodeImageEnabled(false);
        options.setCaptureActivity(null);
        qrLauncher.launch(options);
    }

    private void procesarToken(String token) {
        setLoading(true);
        llResultado.setVisibility(View.GONE);

        Map<String, String> body = new HashMap<>();
        body.put("token", token);

        String server = session.getServerUrl();
        String auth   = session.getToken();

        RetrofitClient.getInstance(server).getApiService()
            .scanQr(auth, body)
            .enqueue(new Callback<QrScanResponse>() {
                @Override
                public void onResponse(Call<QrScanResponse> call,
                                        Response<QrScanResponse> resp) {
                    setLoading(false);
                    if (resp.isSuccessful() && resp.body() != null) {
                        QrScanResponse r = resp.body();
                        if (r.exito) {
                            mostrarExito(r);
                        } else {
                            mostrarError(r.mensaje != null ? r.mensaje : "Error al registrar asistencia.");
                        }
                    } else {
                        mostrarError("Error del servidor (" + resp.code() + ").");
                    }
                }

                @Override
                public void onFailure(Call<QrScanResponse> call, Throwable t) {
                    setLoading(false);
                    mostrarError("No se pudo conectar al servidor.\n" + t.getMessage());
                }
            });
    }

    private void mostrarExito(QrScanResponse r) {
        llResultado.setVisibility(View.VISIBLE);
        llResultado.setBackgroundColor(0xFF0D3321);
        tvResultado.setTextColor(0xFF22C55E);
        tvResultado.setText(
            "✔  Asistencia registrada\n\n" +
            "Evento: " + (r.nombreEvento != null ? r.nombreEvento : "") + "\n" +
            String.format("Horas acreditadas: +%.1f h", r.horas) + "\n" +
            "Fecha: " + (r.fechaEscaneo != null ? r.fechaEscaneo : "") + "\n\n" +
            "¡Listo! Ya podés ver el registro en tu Historial."
        );
        etTokenManual.setText("");
        tvToken.setVisibility(View.GONE);
    }

    private void mostrarError(String msg) {
        llResultado.setVisibility(View.VISIBLE);
        llResultado.setBackgroundColor(0xFF3D0000);
        tvResultado.setTextColor(0xFFEF4444);
        tvResultado.setText(msg);
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnEscanear.setEnabled(!loading);
        btnEnviar.setEnabled(!loading);
    }
}

package py.edu.nihongakko.pasantias.ui;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import py.edu.nihongakko.pasantias.R;
import py.edu.nihongakko.pasantias.api.*;
import py.edu.nihongakko.pasantias.util.SessionManager;

import java.util.HashMap;
import java.util.Map;

public class PerfilFragment extends Fragment {

    private SessionManager session;

    // Views
    private TextView tvNombreCompleto, tvCedula, tvCarrera, tvSemestre;
    private EditText etEmail, etPwActual, etPwNueva, etPwConfirm;
    private Button btnGuardarEmail, btnCambiarPw, btnLogout;
    private TextView tvEmailStatus, tvPwStatus;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                              @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_perfil, container, false);

        session = new SessionManager(requireContext());

        tvNombreCompleto = v.findViewById(R.id.tvNombreCompleto);
        tvCedula         = v.findViewById(R.id.tvCedula);
        tvCarrera        = v.findViewById(R.id.tvCarrera);
        tvSemestre       = v.findViewById(R.id.tvSemestre);
        etEmail          = v.findViewById(R.id.etEmail);
        etPwActual       = v.findViewById(R.id.etPwActual);
        etPwNueva        = v.findViewById(R.id.etPwNueva);
        etPwConfirm      = v.findViewById(R.id.etPwConfirm);
        btnGuardarEmail  = v.findViewById(R.id.btnGuardarEmail);
        btnCambiarPw     = v.findViewById(R.id.btnCambiarPw);
        btnLogout        = v.findViewById(R.id.btnLogout);
        tvEmailStatus    = v.findViewById(R.id.tvEmailStatus);
        tvPwStatus       = v.findViewById(R.id.tvPwStatus);

        // Datos del perfil guardados localmente
        tvNombreCompleto.setText(session.getNombreCompleto());
        tvCedula.setText("Cédula: " + session.getCedula());
        tvCarrera.setText(session.getCarrera());
        tvSemestre.setText("Semestre: " + session.getSemestre());
        if (!session.getEmail().isEmpty()) {
            etEmail.setText(session.getEmail());
        }

        btnGuardarEmail.setOnClickListener(btn -> guardarEmail());
        btnCambiarPw.setOnClickListener(btn -> cambiarPassword());
        btnLogout.setOnClickListener(btn -> {
            // Cerrar sesión (local inmediato, luego llama al servidor)
            try {
                RetrofitClient.getInstance(session.getServerUrl()).getApiService()
                    .logout(session.getToken())
                    .enqueue(new Callback<SimpleResponse>() {
                        @Override public void onResponse(Call<SimpleResponse> c, Response<SimpleResponse> r) {}
                        @Override public void onFailure(Call<SimpleResponse> c, Throwable t) {}
                    });
            } catch (Exception ignored) {}
            ((MainActivity) requireActivity()).logout();
        });

        return v;
    }

    private void guardarEmail() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty() || !email.contains("@")) {
            tvEmailStatus.setText("Email inválido.");
            tvEmailStatus.setTextColor(0xFFEF4444);
            tvEmailStatus.setVisibility(View.VISIBLE);
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("email", email);

        RetrofitClient.getInstance(session.getServerUrl()).getApiService()
            .cambiarEmail(session.getToken(), body)
            .enqueue(new Callback<SimpleResponse>() {
                @Override
                public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> resp) {
                    if (!isAdded()) return;
                    if (resp.isSuccessful() && resp.body() != null && resp.body().ok) {
                        session.updateEmail(email);
                        tvEmailStatus.setText("✔ Email actualizado.");
                        tvEmailStatus.setTextColor(0xFF22C55E);
                    } else {
                        tvEmailStatus.setText("Error al guardar el email.");
                        tvEmailStatus.setTextColor(0xFFEF4444);
                    }
                    tvEmailStatus.setVisibility(View.VISIBLE);
                }

                @Override
                public void onFailure(Call<SimpleResponse> call, Throwable t) {
                    if (!isAdded()) return;
                    tvEmailStatus.setText("Sin conexión al servidor.");
                    tvEmailStatus.setTextColor(0xFFEF4444);
                    tvEmailStatus.setVisibility(View.VISIBLE);
                }
            });
    }

    private void cambiarPassword() {
        String actual   = etPwActual.getText().toString();
        String nueva    = etPwNueva.getText().toString();
        String confirm  = etPwConfirm.getText().toString();

        if (actual.isEmpty() || nueva.isEmpty() || confirm.isEmpty()) {
            showPwStatus("Completá todos los campos.", false);
            return;
        }
        if (!nueva.equals(confirm)) {
            showPwStatus("Las contraseñas nuevas no coinciden.", false);
            return;
        }
        if (nueva.length() < 8) {
            showPwStatus("La contraseña debe tener al menos 8 caracteres.", false);
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("password_actual", actual);
        body.put("password_nueva",  nueva);

        RetrofitClient.getInstance(session.getServerUrl()).getApiService()
            .cambiarPassword(session.getToken(), body)
            .enqueue(new Callback<SimpleResponse>() {
                @Override
                public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> resp) {
                    if (!isAdded()) return;
                    if (resp.isSuccessful() && resp.body() != null) {
                        if (resp.body().ok) {
                            showPwStatus("✔ Contraseña actualizada correctamente.", true);
                            etPwActual.setText(""); etPwNueva.setText(""); etPwConfirm.setText("");
                        } else {
                            showPwStatus(resp.body().error != null ?
                                resp.body().error : "Error al cambiar contraseña.", false);
                        }
                    } else {
                        showPwStatus("Error del servidor.", false);
                    }
                }

                @Override
                public void onFailure(Call<SimpleResponse> call, Throwable t) {
                    if (!isAdded()) return;
                    showPwStatus("Sin conexión al servidor.", false);
                }
            });
    }

    private void showPwStatus(String msg, boolean ok) {
        tvPwStatus.setText(msg);
        tvPwStatus.setTextColor(ok ? 0xFF22C55E : 0xFFEF4444);
        tvPwStatus.setVisibility(View.VISIBLE);
    }
}

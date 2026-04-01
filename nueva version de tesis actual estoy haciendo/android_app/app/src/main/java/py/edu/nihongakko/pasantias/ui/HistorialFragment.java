package py.edu.nihongakko.pasantias.ui;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import py.edu.nihongakko.pasantias.R;
import py.edu.nihongakko.pasantias.api.*;
import py.edu.nihongakko.pasantias.util.SessionManager;
import py.edu.nihongakko.pasantias.util.NetworkUtils;

import java.util.List;

public class HistorialFragment extends Fragment {

    private SessionManager session;
    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout llRegistros;
    private TextView tvVacio, tvOffline;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                              @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_historial, container, false);

        session      = new SessionManager(requireContext());
        swipeRefresh = v.findViewById(R.id.swipeRefresh);
        llRegistros  = v.findViewById(R.id.llRegistros);
        tvVacio      = v.findViewById(R.id.tvVacio);
        tvOffline    = v.findViewById(R.id.tvOffline);

        swipeRefresh.setOnRefreshListener(this::loadHistorial);
        swipeRefresh.setColorSchemeResources(android.R.color.holo_blue_bright);

        if (NetworkUtils.isConnected(requireContext())) {
            loadHistorial();
        } else {
            tvOffline.setVisibility(View.VISIBLE);
            tvVacio.setText("Sin conexión. Los registros se muestran cuando hay conexión al servidor.");
            tvVacio.setVisibility(View.VISIBLE);
        }

        return v;
    }

    private void loadHistorial() {
        swipeRefresh.setRefreshing(true);
        tvOffline.setVisibility(View.GONE);

        RetrofitClient.getInstance(session.getServerUrl()).getApiService()
            .getHistorial(session.getToken())
            .enqueue(new Callback<HistorialResponse>() {
                @Override
                public void onResponse(Call<HistorialResponse> call,
                                        Response<HistorialResponse> resp) {
                    swipeRefresh.setRefreshing(false);
                    if (resp.isSuccessful() && resp.body() != null
                            && resp.body().error == null) {
                        renderHistorial(resp.body().registros);
                    } else {
                        tvVacio.setText("Error al cargar el historial.");
                        tvVacio.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onFailure(Call<HistorialResponse> call, Throwable t) {
                    swipeRefresh.setRefreshing(false);
                    tvOffline.setVisibility(View.VISIBLE);
                    tvVacio.setText("Sin conexión al servidor.");
                    tvVacio.setVisibility(View.VISIBLE);
                }
            });
    }

    private void renderHistorial(List<RegistroApi> registros) {
        if (!isAdded()) return;
        llRegistros.removeAllViews();

        if (registros == null || registros.isEmpty()) {
            tvVacio.setText("No tenés registros de horas todavía.");
            tvVacio.setVisibility(View.VISIBLE);
            return;
        }
        tvVacio.setVisibility(View.GONE);

        for (RegistroApi r : registros) {
            View item = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_registro, llRegistros, false);

            TextView tvFecha   = item.findViewById(R.id.tvFecha);
            TextView tvAct     = item.findViewById(R.id.tvActividad);
            TextView tvHoras   = item.findViewById(R.id.tvHoras);
            TextView tvEstado  = item.findViewById(R.id.tvEstado);
            TextView tvLugar   = item.findViewById(R.id.tvLugar);
            TextView tvOrigen  = item.findViewById(R.id.tvOrigen);
            TextView tvObs     = item.findViewById(R.id.tvObservaciones);

            tvFecha.setText(r.fecha);
            tvAct.setText(r.actividad != null && !r.actividad.isEmpty() ? r.actividad : "—");
            tvHoras.setText(String.format("%.1f h", r.totalHoras));
            tvEstado.setText(estadoLabel(r.estado));
            tvEstado.setTextColor(estadoColor(r.estado));
            tvLugar.setText(r.lugar != null && !r.lugar.isEmpty() ? r.lugar : "");
            tvOrigen.setText("QR".equals(r.origen) ? "📲 QR" : "✏ Manual");

            if (r.observaciones != null && !r.observaciones.isEmpty()
                    && "rechazado".equals(r.estado)) {
                tvObs.setText("Motivo: " + r.observaciones);
                tvObs.setVisibility(View.VISIBLE);
            } else {
                tvObs.setVisibility(View.GONE);
            }

            llRegistros.addView(item);
        }
    }

    private String estadoLabel(String e) {
        switch (e) {
            case "aprobado":   return "✔ Aprobado";
            case "rechazado":  return "✕ Rechazado";
            default:           return "⏳ Pendiente";
        }
    }

    private int estadoColor(String e) {
        switch (e) {
            case "aprobado":  return 0xFF22C55E;
            case "rechazado": return 0xFFEF4444;
            default:          return 0xFFF59E0B;
        }
    }
}

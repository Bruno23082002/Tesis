package py.edu.nihongakko.pasantias.ui;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.gson.Gson;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import py.edu.nihongakko.pasantias.R;
import py.edu.nihongakko.pasantias.api.*;
import py.edu.nihongakko.pasantias.util.SessionManager;
import py.edu.nihongakko.pasantias.util.NetworkUtils;

public class DashboardFragment extends Fragment {

    private SessionManager session;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvNombre, tvResumen, tvPorcentaje, tvSinConexion;
    private ProgressBar pbGlobal;
    private LinearLayout llActividades;
    private final Gson gson = new Gson();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                              @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_dashboard, container, false);

        session       = new SessionManager(requireContext());
        swipeRefresh  = v.findViewById(R.id.swipeRefresh);
        tvNombre      = v.findViewById(R.id.tvNombre);
        tvResumen     = v.findViewById(R.id.tvResumen);
        tvPorcentaje  = v.findViewById(R.id.tvPorcentaje);
        pbGlobal      = v.findViewById(R.id.pbGlobal);
        llActividades = v.findViewById(R.id.llActividades);
        tvSinConexion = v.findViewById(R.id.tvSinConexion);

        tvNombre.setText("Hola, " + session.getNombre() + " 👋");

        swipeRefresh.setOnRefreshListener(this::loadDashboard);
        swipeRefresh.setColorSchemeResources(android.R.color.holo_blue_bright);

        // Intentar cargar datos
        if (NetworkUtils.isConnected(requireContext())) {
            loadDashboard();
        } else {
            loadOffline();
        }

        return v;
    }

    private void loadDashboard() {
        swipeRefresh.setRefreshing(true);
        tvSinConexion.setVisibility(View.GONE);

        String server = session.getServerUrl();
        String token  = session.getToken();

        RetrofitClient.getInstance(server).getApiService()
            .getDashboard(token)
            .enqueue(new Callback<DashboardResponse>() {
                @Override
                public void onResponse(Call<DashboardResponse> call,
                                        Response<DashboardResponse> resp) {
                    swipeRefresh.setRefreshing(false);
                    if (resp.isSuccessful() && resp.body() != null
                            && resp.body().error == null) {
                        DashboardResponse data = resp.body();
                        // Guardar localmente para offline
                        session.saveOfflineData(gson.toJson(data));
                        renderDashboard(data);
                    } else {
                        loadOffline();
                    }
                }

                @Override
                public void onFailure(Call<DashboardResponse> call, Throwable t) {
                    swipeRefresh.setRefreshing(false);
                    loadOffline();
                }
            });
    }

    private void loadOffline() {
        tvSinConexion.setVisibility(View.VISIBLE);
        String json = session.getOfflineData();
        if (json != null && !json.isEmpty()) {
            try {
                DashboardResponse data = gson.fromJson(json, DashboardResponse.class);
                renderDashboard(data);
            } catch (Exception e) {
                tvResumen.setText("Sin datos guardados aún. Conectate al servidor para sincronizar.");
            }
        } else {
            tvResumen.setText("Sin datos guardados. Conectate al servidor para ver tu progreso.");
        }
    }

    private void renderDashboard(DashboardResponse data) {
        if (!isAdded()) return;

        // Resumen general
        int pct = (int) data.porcentaje;
        pbGlobal.setProgress(pct);
        tvPorcentaje.setText(pct + "%");
        tvResumen.setText(String.format(
            "%.1fh completadas de %.1fh requeridas  •  %.1fh restantes\n%d de %d actividades completadas",
            data.totalCompletadas, data.totalRequeridas, data.totalRestantes,
            data.actividadesCompletas, data.actividadesTotal));

        // Lista de actividades
        llActividades.removeAllViews();
        if (data.asignaciones == null || data.asignaciones.isEmpty()) {
            TextView tv = new TextView(requireContext());
            tv.setText("Sin actividades asignadas aún.");
            tv.setTextColor(0xFF64748B);
            tv.setTextSize(13);
            llActividades.addView(tv);
            return;
        }

        for (AsignacionApi a : data.asignaciones) {
            View card = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_actividad_card, llActividades, false);

            TextView tvNombreAct  = card.findViewById(R.id.tvNombreAct);
            TextView tvTipo       = card.findViewById(R.id.tvTipo);
            TextView tvHoras      = card.findViewById(R.id.tvHoras);
            TextView tvEstado     = card.findViewById(R.id.tvEstado);
            ProgressBar pbAct     = card.findViewById(R.id.pbActividad);

            tvNombreAct.setText(a.actividad);
            tvTipo.setText(a.tipo.equals("pasantia") ? "Pasantía" : "Extensión");
            tvHoras.setText(String.format("%.1fh / %.1fh", a.horasCompletadas, a.horasRequeridas));
            tvEstado.setText(estadoLabel(a.estado));
            tvEstado.setTextColor(estadoColor(a.estado));
            pbAct.setProgress((int) a.porcentaje);

            llActividades.addView(card);
        }
    }

    private String estadoLabel(String estado) {
        switch (estado) {
            case "completado":  return "✔ Completado";
            case "en_progreso": return "● En progreso";
            case "pendiente":   return "○ Pendiente";
            default:            return estado;
        }
    }

    private int estadoColor(String estado) {
        switch (estado) {
            case "completado":  return 0xFF22C55E;
            case "en_progreso": return 0xFF3B82F6;
            default:            return 0xFFF59E0B;
        }
    }
}

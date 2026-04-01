package py.edu.nihongakko.pasantias.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import py.edu.nihongakko.pasantias.R;
import py.edu.nihongakko.pasantias.util.SessionManager;
import py.edu.nihongakko.pasantias.util.NetworkUtils;

public class MainActivity extends AppCompatActivity {

    private SessionManager session;
    private TextView tvConnStatus;
    private BottomNavigationView bottomNav;

    // Fragments
    private DashboardFragment   dashboardFragment;
    private HistorialFragment   historialFragment;
    private QrScanFragment      qrScanFragment;
    private PerfilFragment      perfilFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            goToLogin(); return;
        }

        tvConnStatus = findViewById(R.id.tvConnStatus);
        bottomNav    = findViewById(R.id.bottomNav);

        // Inicializar fragments
        dashboardFragment = new DashboardFragment();
        historialFragment = new HistorialFragment();
        qrScanFragment    = new QrScanFragment();
        perfilFragment    = new PerfilFragment();

        // Fragment inicial
        loadFragment(dashboardFragment);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if      (id == R.id.nav_dashboard) loadFragment(dashboardFragment);
            else if (id == R.id.nav_historial)  loadFragment(historialFragment);
            else if (id == R.id.nav_qr)         loadFragment(qrScanFragment);
            else if (id == R.id.nav_perfil)     loadFragment(perfilFragment);
            return true;
        });

        updateConnStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateConnStatus();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit();
    }

    /** Actualiza el banner de estado de conexión (online / offline). */
    public void updateConnStatus() {
        boolean online = NetworkUtils.isConnected(this);
        if (online) {
            tvConnStatus.setText("🟢  En línea — datos sincronizados con el servidor");
            tvConnStatus.setBackgroundColor(0xFF0D3321);
        } else {
            tvConnStatus.setText("🔴  Sin conexión — mostrando datos locales guardados");
            tvConnStatus.setBackgroundColor(0xFF2D1B00);
        }
    }

    public SessionManager getSession() { return session; }

    /** Selecciona el tab de QR desde otro fragment. */
    public void navigateToQr() {
        bottomNav.setSelectedItemId(R.id.nav_qr);
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    public void logout() {
        session.logout();
        goToLogin();
    }
}

package py.edu.nihongakko.pasantias.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gestiona la sesión del usuario: token de autenticación, datos del perfil
 * y URL del servidor. Persiste entre cierres de la app.
 */
public class SessionManager {

    private static final String PREF_NAME   = "ung_pasantias_session";
    private static final String KEY_TOKEN   = "auth_token";
    private static final String KEY_ID      = "user_id";
    private static final String KEY_NOMBRE  = "user_nombre";
    private static final String KEY_APELLIDO= "user_apellido";
    private static final String KEY_CEDULA  = "user_cedula";
    private static final String KEY_EMAIL   = "user_email";
    private static final String KEY_CARRERA = "user_carrera";
    private static final String KEY_SEMESTRE= "user_semestre";
    private static final String KEY_SERVER  = "server_url";
    // Modo offline: datos sincronizados localmente
    private static final String KEY_OFFLINE_DATA = "offline_json";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs  = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // ── Sesión ────────────────────────────────────────────────────────────────

    public void saveSession(String token, int id, String nombre, String apellido,
                             String cedula, String email, String carrera, String semestre) {
        editor.putString(KEY_TOKEN,    token);
        editor.putInt   (KEY_ID,       id);
        editor.putString(KEY_NOMBRE,   nombre);
        editor.putString(KEY_APELLIDO, apellido);
        editor.putString(KEY_CEDULA,   cedula);
        editor.putString(KEY_EMAIL,    email);
        editor.putString(KEY_CARRERA,  carrera);
        editor.putString(KEY_SEMESTRE, semestre);
        editor.apply();
    }

    public boolean isLoggedIn()    { return prefs.contains(KEY_TOKEN) && !getToken().isEmpty(); }
    public String  getToken()      { return prefs.getString(KEY_TOKEN,    ""); }
    public int     getUserId()     { return prefs.getInt   (KEY_ID,        0); }
    public String  getNombre()     { return prefs.getString(KEY_NOMBRE,   ""); }
    public String  getApellido()   { return prefs.getString(KEY_APELLIDO, ""); }
    public String  getNombreCompleto() { return getNombre() + " " + getApellido(); }
    public String  getCedula()     { return prefs.getString(KEY_CEDULA,   ""); }
    public String  getEmail()      { return prefs.getString(KEY_EMAIL,    ""); }
    public String  getCarrera()    { return prefs.getString(KEY_CARRERA,  ""); }
    public String  getSemestre()   { return prefs.getString(KEY_SEMESTRE, ""); }

    public void updateEmail(String email) {
        editor.putString(KEY_EMAIL, email); editor.apply();
    }

    public void logout() {
        // Solo limpia token y datos de usuario, mantiene server URL
        String serverUrl = getServerUrl();
        editor.clear(); editor.apply();
        setServerUrl(serverUrl);
    }

    // ── Servidor ──────────────────────────────────────────────────────────────

    public void setServerUrl(String url) {
        // Normalizar: asegurar http:// y trailing slash
        if (!url.startsWith("http")) url = "http://" + url;
        if (!url.endsWith("/"))      url = url + "/";
        editor.putString(KEY_SERVER, url); editor.apply();
    }

    public String getServerUrl() {
        return prefs.getString(KEY_SERVER, "");
    }

    public boolean hasServerUrl() {
        return !getServerUrl().isEmpty();
    }

    // ── Datos offline ─────────────────────────────────────────────────────────

    public void saveOfflineData(String json) {
        editor.putString(KEY_OFFLINE_DATA, json); editor.apply();
    }

    public String getOfflineData() {
        return prefs.getString(KEY_OFFLINE_DATA, "");
    }

    public boolean hasOfflineData() {
        return !getOfflineData().isEmpty();
    }
}

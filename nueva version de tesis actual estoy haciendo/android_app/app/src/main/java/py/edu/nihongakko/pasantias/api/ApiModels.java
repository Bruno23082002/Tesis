package py.edu.nihongakko.pasantias.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// ── Login ─────────────────────────────────────────────────────────────────────

class LoginResponse {
    public String token;
    public String error;
    public UsuarioApi usuario;
}

class UsuarioApi {
    public int id;
    public String nombre, apellido, cedula, email, carrera, semestre;
}

// ── Ping ──────────────────────────────────────────────────────────────────────

class PingResponse {
    public boolean ok;
    public String server, version;
}

// ── Simple response ───────────────────────────────────────────────────────────

class SimpleResponse {
    public boolean ok;
    public String error, mensaje;
}

// ── Dashboard ─────────────────────────────────────────────────────────────────

class DashboardResponse {
    @SerializedName("total_requeridas")  public double totalRequeridas;
    @SerializedName("total_completadas") public double totalCompletadas;
    @SerializedName("total_restantes")   public double totalRestantes;
    @SerializedName("actividades_total") public int actividadesTotal;
    @SerializedName("actividades_completas") public int actividadesCompletas;
    @SerializedName("horas_por_qr")      public double horasPorQr;
    @SerializedName("porcentaje")        public double porcentaje;
    public List<AsignacionApi> asignaciones;
    public String error;
}

class AsignacionApi {
    public int id;
    public String actividad, tipo, estado;
    @SerializedName("horas_requeridas")  public double horasRequeridas;
    @SerializedName("horas_completadas") public double horasCompletadas;
    @SerializedName("horas_restantes")   public double horasRestantes;
    @SerializedName("porcentaje")        public double porcentaje;
}

// ── Historial ─────────────────────────────────────────────────────────────────

class HistorialResponse {
    public List<RegistroApi> registros;
    public String error;
}

class RegistroApi {
    public int id;
    public String fecha, actividad, lugar, descripcion;
    @SerializedName("hora_entrada")  public String horaEntrada;
    @SerializedName("hora_salida")   public String horaSalida;
    @SerializedName("total_horas")   public double totalHoras;
    public String estado, origen, observaciones;
}

// ── QR ────────────────────────────────────────────────────────────────────────

class QrScanResponse {
    public boolean exito;
    public String mensaje, error;
    @SerializedName("nombre_evento") public String nombreEvento;
    public double horas;
    @SerializedName("fecha_escaneo") public String fechaEscaneo;
    @SerializedName("error_red")     public boolean errorRed;
    @SerializedName("ip_cliente")    public String ipCliente;
    @SerializedName("red_requerida") public String redRequerida;
}

// ── Perfil ────────────────────────────────────────────────────────────────────

class PerfilResponse {
    public int id;
    public String nombre, apellido, cedula, email, carrera, semestre, error;
}

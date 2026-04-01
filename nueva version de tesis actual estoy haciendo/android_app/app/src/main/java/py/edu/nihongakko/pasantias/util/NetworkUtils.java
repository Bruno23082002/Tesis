package py.edu.nihongakko.pasantias.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.os.Build;
import java.net.InetAddress;

public class NetworkUtils {

    /** Verifica si el dispositivo tiene conexión de red activa. */
    public static boolean isConnected(Context ctx) {
        ConnectivityManager cm =
            (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return nc != null && (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                               nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                               nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    /** Verifica si está conectado específicamente por WiFi. */
    public static boolean isOnWifi(Context ctx) {
        ConnectivityManager cm =
            (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return nc != null && nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }

    /**
     * Obtiene la IP del celular en la red WiFi actual.
     * Retorna String vacío si no está en WiFi.
     */
    public static String getWifiIpAddress(Context ctx) {
        WifiManager wm = (WifiManager) ctx.getApplicationContext()
                          .getSystemService(Context.WIFI_SERVICE);
        if (wm == null) return "";
        int ip = wm.getConnectionInfo().getIpAddress();
        if (ip == 0) return "";
        return String.format("%d.%d.%d.%d",
                (ip & 0xff), (ip >> 8 & 0xff),
                (ip >> 16 & 0xff), (ip >> 24 & 0xff));
    }

    /** Intenta conectar al servidor en segundo plano. Retorna true si responde. */
    public static boolean canReachServer(String host, int port, int timeoutMs) {
        try {
            InetAddress addr = InetAddress.getByName(host);
            return addr.isReachable(timeoutMs);
        } catch (Exception e) {
            return false;
        }
    }
}

package iavo.main.config;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Adresse joignable depuis le réseau local, ou adresse configurée explicitement. */
public final class PublicUrl {
    private PublicUrl() {
    }

    public static String base() {
        String configured = System.getProperty("medical.public.base.url");
        if (configured == null || configured.isBlank()) {
            configured = System.getenv("MEDICAL_PUBLIC_BASE_URL");
        }
        if (configured == null || configured.isBlank()) {
            configured = "http://" + localAddress() + ":8081/Medical";
        }
        String base = configured.trim().replaceAll("/+$", "");
        URI uri = URI.create(base);
        if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || uri.getQuery() != null || uri.getFragment() != null
                || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("Adresse invalide : configurez MEDICAL_PUBLIC_BASE_URL.");
        }
        return base;
    }

    private static String localAddress() {
        try {
            List<NetworkInterface> interfaces = new ArrayList<>(Collections.list(NetworkInterface.getNetworkInterfaces()));
            interfaces.sort(Comparator.comparingInt(PublicUrl::priority));
            for (NetworkInterface network : interfaces) {
                String name = (network.getName() + " " + network.getDisplayName()).toLowerCase(Locale.ROOT);
                if (!network.isUp() || network.isLoopback() || network.isVirtual()
                        || name.contains("virtual") || name.contains("hyper-v") || name.contains("wsl")) {
                    continue;
                }
                for (InetAddress address : Collections.list(network.getInetAddresses())) {
                    if (address instanceof Inet4Address && address.isSiteLocalAddress() && !address.isLoopbackAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            throw new IllegalStateException("Impossible de détecter l'adresse réseau du PC.", e);
        }
        throw new IllegalStateException("Aucune adresse réseau locale détectée. Configurez MEDICAL_PUBLIC_BASE_URL.");
    }

    private static int priority(NetworkInterface network) {
        String name = (network.getName() + " " + network.getDisplayName()).toLowerCase(Locale.ROOT);
        return name.contains("wi-fi") || name.contains("wifi") || name.contains("wireless") || name.contains("wlan") ? 0 : 1;
    }

    public static String patient(String id) {
        return base() + "/api/patient?id=" + id;
    }
}

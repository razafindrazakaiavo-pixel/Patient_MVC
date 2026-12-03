package iavo.main.config;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Collections;

/** Vérifie que le client appartient à un sous-réseau local actif du serveur. */
public final class LocalNetwork {
    private LocalNetwork() {
    }

    public static boolean contains(String remoteAddress) {
        try {
            InetAddress remote = InetAddress.getByName(remoteAddress);
            if (remote.isLoopbackAddress()) {
                return true;
            }
            if (!(remote instanceof Inet4Address) || !remote.isSiteLocalAddress()) {
                return false;
            }
            for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                String name = (network.getName() + " " + network.getDisplayName()).toLowerCase(java.util.Locale.ROOT);
                if (!network.isUp() || network.isLoopback() || network.isVirtual()
                        || name.contains("virtual") || name.contains("hyper-v") || name.contains("wsl")) {
                    continue;
                }
                for (InterfaceAddress iface : network.getInterfaceAddresses()) {
                    InetAddress local = iface.getAddress();
                    int prefix = iface.getNetworkPrefixLength();
                    if (local instanceof Inet4Address && local.isSiteLocalAddress() && prefix > 0 && prefix <= 32
                            && sameSubnet(remote.getAddress(), local.getAddress(), prefix)) {
                        return true;
                    }
                }
            }
        } catch (SocketException | UnknownHostException e) {
            return false;
        }
        return false;
    }

    private static boolean sameSubnet(byte[] first, byte[] second, int prefix) {
        for (int i = 0; i < 4; i++) {
            int bits = Math.min(8, Math.max(0, prefix - i * 8));
            int mask = bits == 0 ? 0 : (0xff << (8 - bits)) & 0xff;
            if (((first[i] ^ second[i]) & mask) != 0) {
                return false;
            }
        }
        return true;
    }
}

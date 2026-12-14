package org.example.auditoriapc.recoleccion;

import org.example.auditoriapc.modelo.Auditoria;

import java.util.List;
import java.util.Set;

public final class Identificador {

    // UUID de fábrica que traen muchas placas y que se repite entre equipos
    private static final Set<String> UUID_GENERICOS = Set.of(
            "03000200-0400-0500-0006-000700080009",
            "00020003-0004-0005-0006-000700080009",
            "11111111-1111-1111-1111-111111111111",
            "12345678-1234-5678-90ab-cddeefaabbcc");

    private static final Set<String> SERIES_GENERICAS = Set.of(
            "0", "123456789", "1234567890", "default string", "none", "n/a", "not applicable",
            "system serial number", "to be filled by o.e.m.", "xxxxxxxx");

    private Identificador() { }

    // UUID de la placa si es confiable; si no, serie de la placa, luego una MAC y por último el nombre del equipo
    public static String de(Auditoria a) {
        String uuid = a.placa().uuid();
        if (uuidValido(uuid)) return uuid.toLowerCase();
        String serie = a.placa().serie();
        if (serieValida(serie)) return "SN-" + serie;
        List<String> macs = macs(a);
        if (!macs.isEmpty()) return "MAC-" + macs.get(0).replace(":", "");
        return "PC-" + a.sistema().hostname();
    }

    // Direcciones MAC de las tarjetas reales del equipo, para que la API distinga máquinas con el mismo UUID
    public static List<String> macs(Auditoria a) {
        return a.adaptadores().stream()
                .map(r -> r.mac())
                .filter(m -> m != null && !m.isBlank())
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .toList();
    }

    private static boolean uuidValido(String u) {
        if (u == null) return false;
        String limpio = u.replace("-", "").toLowerCase();
        return limpio.length() >= 16
                && !UUID_GENERICOS.contains(u.toLowerCase())
                && !limpio.chars().allMatch(c -> c == '0')
                && !limpio.chars().allMatch(c -> c == 'f');
    }

    private static boolean serieValida(String s) {
        if (s == null) return false;
        String t = s.trim().toLowerCase();
        return t.length() >= 6
                && !SERIES_GENERICAS.contains(t)
                && !t.chars().allMatch(c -> c == t.charAt(0));
    }
}
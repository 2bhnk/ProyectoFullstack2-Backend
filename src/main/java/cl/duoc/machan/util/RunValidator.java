package cl.duoc.machan.util;

import java.util.Locale;

/**
 * Validación y normalización de RUN chileno.
 *
 * El RUN se guarda siempre como "12345678-9" (sin puntos y con guion).
 * El dígito verificador se calcula con el algoritmo módulo 11.
 */
public final class RunValidator {

    private RunValidator() {
    }

    /** Deja el RUN en formato 12345678-9 (sin puntos ni espacios). */
    public static String normalizar(String run) {
        if (run == null) {
            return null;
        }
        String limpio = run.replace(".", "").replace(" ", "").trim().toUpperCase(Locale.ROOT);
        if (limpio.contains("-")) {
            return limpio;
        }
        if (limpio.length() < 2) {
            return limpio;
        }
        return limpio.substring(0, limpio.length() - 1) + "-" + limpio.substring(limpio.length() - 1);
    }

    /** Valida formato y dígito verificador. Un RUN nulo se considera inválido. */
    public static boolean esValido(String run) {
        String normalizado = normalizar(run);
        if (normalizado == null || !normalizado.matches("^\\d{7,8}-[\\dK]$")) {
            return false;
        }

        String[] partes = normalizado.split("-");
        int cuerpo = Integer.parseInt(partes[0]);
        char dv = partes[1].charAt(0);

        int suma = 0;
        int factor = 2;
        int numero = cuerpo;
        while (numero > 0) {
            suma += (numero % 10) * factor;
            numero /= 10;
            factor = factor == 7 ? 2 : factor + 1;
        }

        int resto = 11 - (suma % 11);
        char esperado;
        if (resto == 11) {
            esperado = '0';
        } else if (resto == 10) {
            esperado = 'K';
        } else {
            esperado = (char) ('0' + resto);
        }
        return dv == esperado;
    }
}

import java.util.Scanner;

public class Soporte_Tecnico {

    static Scanner teclado = new Scanner(System.in);

    static final int MAX_TEC = 10;
    static final int MAX_REP = 100;
    static final int MAX_NOTAS = 5;
    static final int FOLIO_INICIAL = 1001;

    static final int NOMBRE = 0;
    static final int DEPTO = 1;
    static final int DESC = 2;
    static final int TIPO = 3;
    static final int PRIORIDAD = 4;
    static final int ESTADO = 5;
    static final int DETALLE = 6;

    static final String[] TIPOS = {"Red", "Software", "Hardware"};
    static final String[] PRIORIDADES = {"Alta", "Media", "Baja"};

    static String[][] credenciales = {
            {"admin", "1234", "DTI"},
            {"cliente", "abcd", "CLIENTE"}
    };

    static String[] tecNombre = new String[MAX_TEC];
    static String[] tecEsp = new String[MAX_TEC];
    static int[] tecResueltos = new int[MAX_TEC];
    static int[] tecPendientes = new int[MAX_TEC];
    static int totalTec = 0;

    static String[][] reportes = new String[MAX_REP][7];
    static int[] folios = new int[MAX_REP];
    static int[] asignado = new int[MAX_REP];
    static String[][] notas = new String[MAX_REP][MAX_NOTAS];
    static int[] numNotas = new int[MAX_REP];
    static int totalRep = 0;
    static int cerrados = 0;

    public static void main(String[] args) {
        String rol = iniciarSesion();

        if (rol == null) {
            System.out.println("\nDemasiados intentos fallidos. Acceso bloqueado.");
            return;
        }

        if (rol.equals("DTI")) {
            menuDTI();
        } else {
            menuCliente();
        }
    }

    static String iniciarSesion() {
        System.out.println("===== SISTEMA DE REPORTES DTI =====");
        for (int intento = 1; intento <= 3; intento++) {
            System.out.print("Usuario: ");
            String usuario = teclado.nextLine().trim();
            System.out.print("Contraseña: ");
            String clave = teclado.nextLine().trim();

            for (int i = 0; i < credenciales.length; i++) {
                if (credenciales[i][0].equals(usuario) && credenciales[i][1].equals(clave)) {
                    System.out.println("\nBienvenido (" + credenciales[i][2] + ")");
                    return credenciales[i][2];
                }
            }
            System.out.println("Datos incorrectos. Intentos restantes: " + (3 - intento));
        }
        return null;
    }

    static void menuDTI() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n===== MENÚ DTI =====");
            System.out.println("1. Registrar técnico");
            System.out.println("2. Ver técnicos");
            System.out.println("3. Levantar reporte");
            System.out.println("4. Ver reportes y estado");
            System.out.println("5. Buscar reporte");
            System.out.println("6. Agregar nota de seguimiento");
            System.out.println("7. Cerrar reporte");
            System.out.println("8. Ver estadísticas");
            System.out.println("0. Salir");
            opcion = leerEntero("Opción: ");

            if (opcion == 1) {
                registrarTecnico();
            } else if (opcion == 2) {
                verTecnicos();
            } else if (opcion == 3) {
                levantarReporte();
            } else if (opcion == 4) {
                verReportes();
            } else if (opcion == 5) {
                buscarReporte(true);
            } else if (opcion == 6) {
                agregarNota();
            } else if (opcion == 7) {
                cerrarReporte();
            } else if (opcion == 8) {
                estadisticas();
            } else if (opcion == 0) {
                estadisticas();
                System.out.println("\nSaliendo del sistema...");
            } else {
                System.out.println("Opción inválida.");
            }
        }
    }

    static void menuCliente() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n===== MENÚ CLIENTE =====");
            System.out.println("1. Levantar reporte");
            System.out.println("2. Consultar mi reporte por folio");
            System.out.println("0. Salir");
            opcion = leerEntero("Opción: ");

            if (opcion == 1) {
                levantarReporte();
            } else if (opcion == 2) {
                buscarReporte(false);
            } else if (opcion == 0) {
                System.out.println("\nSaliendo del sistema...");
            } else {
                System.out.println("Opción inválida.");
            }
        }
    }

    static void registrarTecnico() {
        if (totalTec >= MAX_TEC) {
            System.out.println("Ya no hay espacio para más técnicos.");
            return;
        }

        System.out.print("Nombre del técnico: ");
        String nombre = teclado.nextLine().trim();
        if (nombre.equals("")) {
            System.out.println("El nombre no puede estar vacío.");
            return;
        }

        for (int i = 0; i < totalTec; i++) {
            if (tecNombre[i].equalsIgnoreCase(nombre)) {
                System.out.println("Ese técnico ya está registrado.");
                return;
            }
        }

        int e = elegirOpcion("Especialidad", TIPOS);

        tecNombre[totalTec] = nombre;
        tecEsp[totalTec] = TIPOS[e];
        tecResueltos[totalTec] = 0;
        tecPendientes[totalTec] = 0;
        int nuevo = totalTec;
        totalTec++;
        System.out.println("Técnico registrado.");

        for (int i = 0; i < totalRep; i++) {
            if (asignado[i] == -1 && reportes[i][ESTADO].equals("ABIERTO")
                    && reportes[i][TIPO].equals(tecEsp[nuevo])) {
                asignado[i] = nuevo;
                tecPendientes[nuevo]++;
                System.out.println("Se le asignó el reporte folio " + folios[i]);
            }
        }
    }

    static void verTecnicos() {
        if (totalTec == 0) {
            System.out.println("No hay técnicos registrados.");
            return;
        }
        System.out.println("\n--- TÉCNICOS ---");
        for (int i = 0; i < totalTec; i++) {
            System.out.println((i + 1) + ". " + tecNombre[i]
                    + " | Especialidad: " + tecEsp[i]
                    + " | Resueltos: " + tecResueltos[i]
                    + " | Pendientes: " + tecPendientes[i]);
        }
    }

    static int buscarTecnicoDisponible(String tipo) {
        int mejor = -1;
        for (int t = 0; t < totalTec; t++) {
            if (tecEsp[t].equals(tipo)) {
                if (mejor == -1 || tecPendientes[t] < tecPendientes[mejor]) {
                    mejor = t;
                }
            }
        }
        return mejor;
    }

    static void levantarReporte() {
        if (totalRep >= MAX_REP) {
            System.out.println("Ya no hay espacio para más reportes.");
            return;
        }

        int r = totalRep;
        System.out.print("Nombre de quien reporta: ");
        reportes[r][NOMBRE] = teclado.nextLine().trim();
        System.out.print("Departamento: ");
        reportes[r][DEPTO] = teclado.nextLine().trim();
        System.out.print("Descripción del problema: ");
        reportes[r][DESC] = teclado.nextLine().trim();
        reportes[r][TIPO] = TIPOS[elegirOpcion("Tipo de problema", TIPOS)];
        reportes[r][PRIORIDAD] = PRIORIDADES[elegirOpcion("Prioridad", PRIORIDADES)];
        reportes[r][ESTADO] = "ABIERTO";
        reportes[r][DETALLE] = "";

        folios[r] = FOLIO_INICIAL + r;
        numNotas[r] = 0;

        int t = buscarTecnicoDisponible(reportes[r][TIPO]);
        asignado[r] = t;
        if (t != -1) {
            tecPendientes[t]++;
        }
        totalRep++;

        System.out.println("\nReporte levantado. FOLIO: " + folios[r]);
        if (t != -1) {
            System.out.println("Técnico asignado: " + tecNombre[t]);
        } else {
            System.out.println("Aún no hay técnico de " + reportes[r][TIPO] + "; quedó sin asignar.");
        }
    }

    static void mostrarReporte(int i) {
        System.out.println("\nFolio: " + folios[i]);
        System.out.println("Nombre: " + reportes[i][NOMBRE]);
        System.out.println("Departamento: " + reportes[i][DEPTO]);
        System.out.println("Problema: " + reportes[i][DESC]);
        System.out.println("Tipo: " + reportes[i][TIPO] + " | Prioridad: " + reportes[i][PRIORIDAD]);
        System.out.println("Estado: " + reportes[i][ESTADO]);
        if (asignado[i] != -1) {
            System.out.println("Técnico: " + tecNombre[asignado[i]]);
        } else {
            System.out.println("Técnico: SIN ASIGNAR");
        }
        if (numNotas[i] > 0) {
            System.out.println("Notas de seguimiento:");
            for (int n = 0; n < numNotas[i]; n++) {
                System.out.println("  " + (n + 1) + ") " + notas[i][n]);
            }
        }
        if (reportes[i][ESTADO].equals("CERRADO")) {
            System.out.println("Detalle de cierre: " + reportes[i][DETALLE]);
        }
    }

    static void verReportes() {
        if (totalRep == 0) {
            System.out.println("No hay reportes.");
            return;
        }
        System.out.println("\n--- REPORTES ---");
        for (int i = 0; i < totalRep; i++) {
            mostrarReporte(i);
            System.out.println("------------------------");
        }
    }

    static int buscarIndiceFolio(int folio) {
        for (int i = 0; i < totalRep; i++) {
            if (folios[i] == folio) {
                return i;
            }
        }
        return -1;
    }

    static void buscarReporte(boolean completo) {
        int opcion = 1;
        if (completo) {
            System.out.println("\nBuscar por:");
            System.out.println("1. Folio");
            System.out.println("2. Departamento");
            System.out.println("3. Estado (ABIERTO / CERRADO)");
            System.out.println("4. Prioridad");
            opcion = leerEntero("Opción: ");
        }

        if (opcion == 1) {
            int folio = leerEntero("Folio: ");
            int i = buscarIndiceFolio(folio);
            if (i == -1) {
                System.out.println("No existe ese folio.");
            } else {
                mostrarReporte(i);
            }
            return;
        }

        int columna;
        String texto;
        if (opcion == 2) {
            columna = DEPTO;
            System.out.print("Departamento: ");
        } else if (opcion == 3) {
            columna = ESTADO;
            System.out.print("Estado: ");
        } else if (opcion == 4) {
            columna = PRIORIDAD;
            System.out.print("Prioridad: ");
        } else {
            System.out.println("Opción inválida.");
            return;
        }
        texto = teclado.nextLine().trim();

        int encontrados = 0;
        for (int i = 0; i < totalRep; i++) {
            if (reportes[i][columna].equalsIgnoreCase(texto)) {
                mostrarReporte(i);
                encontrados++;
            }
        }
        if (encontrados == 0) {
            System.out.println("Sin resultados.");
        }
    }

    static void agregarNota() {
        int folio = leerEntero("Folio del reporte: ");
        int i = buscarIndiceFolio(folio);
        if (i == -1) {
            System.out.println("No existe ese folio.");
            return;
        }
        if (reportes[i][ESTADO].equals("CERRADO")) {
            System.out.println("El reporte ya está cerrado.");
            return;
        }
        if (numNotas[i] >= MAX_NOTAS) {
            System.out.println("Este reporte ya tiene el máximo de " + MAX_NOTAS + " notas.");
            return;
        }
        System.out.print("Nota: ");
        String nota = teclado.nextLine().trim();
        if (nota.equals("")) {
            System.out.println("La nota no puede estar vacía.");
            return;
        }
        notas[i][numNotas[i]] = nota;
        numNotas[i]++;
        System.out.println("Nota guardada (" + numNotas[i] + "/" + MAX_NOTAS + ").");
    }

    static void cerrarReporte() {
        int folio = leerEntero("Folio del reporte a cerrar: ");
        int i = buscarIndiceFolio(folio);
        if (i == -1) {
            System.out.println("No existe ese folio.");
            return;
        }
        if (reportes[i][ESTADO].equals("CERRADO")) {
            System.out.println("Ese reporte ya estaba cerrado.");
            return;
        }
        System.out.print("Detalles del cierre (solución aplicada): ");
        String detalle = teclado.nextLine().trim();
        if (detalle.equals("")) {
            System.out.println("Debes indicar los detalles para cerrar.");
            return;
        }

        reportes[i][ESTADO] = "CERRADO";
        reportes[i][DETALLE] = detalle;
        cerrados++;

        if (asignado[i] != -1) {
            tecPendientes[asignado[i]]--;
            tecResueltos[asignado[i]]++;
        }
        System.out.println("Reporte " + folio + " cerrado.");
    }

    static void estadisticas() {
        System.out.println("\n========= ESTADÍSTICAS =========");
        System.out.println("Reportes levantados: " + totalRep);
        System.out.println("Reportes cerrados:   " + cerrados);
        System.out.println("Reportes pendientes: " + (totalRep - cerrados));

        int[] porPrioridad = new int[PRIORIDADES.length];
        for (int i = 0; i < totalRep; i++) {
            for (int p = 0; p < PRIORIDADES.length; p++) {
                if (reportes[i][PRIORIDAD].equals(PRIORIDADES[p])) {
                    porPrioridad[p]++;
                }
            }
        }
        System.out.println("Por prioridad:");
        for (int p = 0; p < PRIORIDADES.length; p++) {
            System.out.println("  " + PRIORIDADES[p] + ": " + porPrioridad[p]);
        }

        if (totalTec > 0) {
            System.out.println("Por técnico:");
            for (int t = 0; t < totalTec; t++) {
                System.out.println("  " + tecNombre[t] + " -> resueltos: "
                        + tecResueltos[t] + ", pendientes: " + tecPendientes[t]);
            }
        }
        System.out.println("================================");
    }

    static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = teclado.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número válido.");
            }
        }
    }

    static int elegirOpcion(String titulo, String[] opciones) {
        while (true) {
            System.out.println(titulo + ":");
            for (int i = 0; i < opciones.length; i++) {
                System.out.println("  " + (i + 1) + ". " + opciones[i]);
            }
            int n = leerEntero("Elige: ");
            if (n >= 1 && n <= opciones.length) {
                return n - 1;
            }
            System.out.println("Opción inválida.");
        }
    }
}

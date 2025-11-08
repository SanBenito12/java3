package com.ilove.construccion;

import com.ilove.construccion.model.Task;
import com.ilove.construccion.service.WeeklyPlanner;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Scanner;

/**
 * Aplicación Maybe-I Planner: un planificador semanal sencillo para practicar CI/CD con Jenkins.
 */
public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        WeeklyPlanner planner = new WeeklyPlanner("Maybe-I Planner");
        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            runDemo(planner);
            return;
        }
        interactiveLoop(planner);
    }

    private static void interactiveLoop(WeeklyPlanner planner) {
        System.out.println("Bienvenido a Maybe-I Planner. Planifica tu semana en minutos.\n");
        boolean running = true;
        while (running) {
            printMenu();
            String option = SCANNER.nextLine().trim();
            switch (option) {
                case "1" -> handleAddTask(planner);
                case "2" -> handleComplete(planner);
                case "3" -> handleList(planner);
                case "4" -> System.out.println(planner.buildSummary());
                case "0" -> {
                    running = false;
                    System.out.println("Hasta luego y buena semana!");
                }
                default -> System.out.println("Opción no válida. Intenta de nuevo.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("------------------------------");
        System.out.println("Selecciona una opción:");
        System.out.println("1. Agregar tarea");
        System.out.println("2. Marcar tarea como completada");
        System.out.println("3. Listar tareas");
        System.out.println("4. Ver resumen");
        System.out.println("0. Salir");
        System.out.print("> ");
    }

    private static void handleAddTask(WeeklyPlanner planner) {
        try {
            System.out.print("Título: ");
            String title = SCANNER.nextLine();
            System.out.print("Descripción (opcional): ");
            String description = SCANNER.nextLine();
            System.out.print("Prioridad (1 alta - 3 baja): ");
            int priority = Integer.parseInt(SCANNER.nextLine());
            System.out.print("Día objetivo (LUNES...DOMINGO): ");
            String dayInput = SCANNER.nextLine();
            DayOfWeek day = DayOfWeek.valueOf(dayInput.trim().toUpperCase(Locale.ROOT));
            Task task = planner.addTask(title, description, priority, day);
            System.out.printf("Tarea '%s' añadida para %s.%n", task.getTitle(), day);
        } catch (IllegalArgumentException ex) {
            System.out.println("No se pudo crear la tarea: " + ex.getMessage());
        }
    }

    private static void handleComplete(WeeklyPlanner planner) {
        System.out.print("Título exacto de la tarea completada: ");
        String title = SCANNER.nextLine();
        planner.completeTask(title).ifPresentOrElse(
                task -> System.out.printf("Tarea '%s' completada.%n", task.getTitle()),
                () -> System.out.println("No encontré una tarea con ese título."));
    }

    private static void handleList(WeeklyPlanner planner) {
        if (planner.getTasks().isEmpty()) {
            System.out.println("Aún no hay tareas. Agrega la primera!");
            return;
        }
        System.out.println("Tareas planificadas:");
        planner.getTasks().forEach(task -> System.out.println(" - " + task));
        System.out.println(planner.buildSummary());
    }

    private static void runDemo(WeeklyPlanner planner) {
        planner.addTask("Definir backlog", "Revisar ideas Maybe-I", 1, DayOfWeek.MONDAY);
        planner.addTask("Preparar demo", "Configurar entorno Jenkins", 2, DayOfWeek.WEDNESDAY);
        planner.addTask("Retro semanal", "Aprender algo nuevo", 3, DayOfWeek.FRIDAY);
        planner.completeTask("Definir backlog");

        System.out.println("Ejecución demo (modo no interactivo)");
        System.out.println(planner.buildSummary());
        planner.getTasks().forEach(task -> System.out.println(" - " + task));
        System.out.println("Fin de la demo. Ejecuta sin --demo para usar el modo interactivo.");
    }
}

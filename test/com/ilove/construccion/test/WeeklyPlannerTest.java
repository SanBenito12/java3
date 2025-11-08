package com.ilove.construccion.test;

import com.ilove.construccion.model.Task;
import com.ilove.construccion.service.WeeklyPlanner;

import java.time.DayOfWeek;
import java.util.List;

/**
 * Pequeña batería de pruebas sin dependencias externas.
 * Usa assertions manuales para validar la lógica principal de WeeklyPlanner.
 */
public final class WeeklyPlannerTest {

    public static void main(String[] args) {
        int failures = 0;
        failures += runTest("addTaskSortsByPriority", WeeklyPlannerTest::addTaskSortsByPriority);
        failures += runTest("completeTaskUpdatesSummary", WeeklyPlannerTest::completeTaskUpdatesSummary);
        failures += runTest("completeTaskIgnoresUnknownTitles", WeeklyPlannerTest::completeTaskIgnoresUnknownTitles);

        if (failures > 0) {
            throw new AssertionError(failures + " test(s) failed");
        }
        System.out.println("WeeklyPlannerTest: todos los tests pasaron.");
    }

    private static int runTest(String name, TestCase testCase) {
        try {
            testCase.execute();
            System.out.println("✔ " + name);
            return 0;
        } catch (AssertionError error) {
            System.err.println("✘ " + name + ": " + error.getMessage());
            return 1;
        }
    }

    private static void addTaskSortsByPriority() {
        WeeklyPlanner planner = new WeeklyPlanner("Test");
        planner.addTask("Media", "", 2, DayOfWeek.TUESDAY);
        planner.addTask("Alta", "", 1, DayOfWeek.MONDAY);
        planner.addTask("Baja", "", 3, DayOfWeek.WEDNESDAY);

        List<Task> tasks = planner.getTasks();
        assertEquals("Alta", tasks.get(0).getTitle(), "La primera tarea debe ser la de mayor prioridad.");
        assertEquals("Media", tasks.get(1).getTitle(), "La segunda tarea debe respetar el orden por prioridad.");
        assertEquals("Baja", tasks.get(2).getTitle(), "La última tarea debe ser la de menor prioridad.");
    }

    private static void completeTaskUpdatesSummary() {
        WeeklyPlanner planner = new WeeklyPlanner("Test");
        planner.addTask("Revisión", "", 2, DayOfWeek.THURSDAY);
        planner.addTask("Demo", "", 1, DayOfWeek.FRIDAY);

        boolean completed = planner.completeTask("Revisión").isPresent();
        assertTrue(completed, "Debe marcar la tarea existente como completada.");
        assertEquals(1, planner.getPendingTasks().size(), "Debe haber una tarea pendiente después de completar una.");

        String summary = planner.buildSummary();
        assertTrue(summary.contains("2 tareas creadas"), "El resumen debe indicar 2 tareas creadas.");
        assertTrue(summary.contains("1 pendientes"), "El resumen debe reflejar 1 pendiente.");
        assertTrue(summary.contains("1 completadas"), "El resumen debe reflejar 1 completada.");
    }

    private static void completeTaskIgnoresUnknownTitles() {
        WeeklyPlanner planner = new WeeklyPlanner("Test");
        planner.addTask("Documentar", "", 2, DayOfWeek.MONDAY);

        boolean completed = planner.completeTask("Inexistente").isPresent();
        assertFalse(completed, "No debe completar tareas inexistentes.");
        assertEquals(1, planner.getPendingTasks().size(), "Las tareas pendientes no deben cambiar.");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " (esperado: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " (esperado: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface TestCase {
        void execute();
    }
}

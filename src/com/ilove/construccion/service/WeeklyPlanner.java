package com.ilove.construccion.service;

import com.ilove.construccion.model.Task;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Maneja un conjunto pequeño de tareas semanales. Ideal para demos y prácticas de CI.
 */
public class WeeklyPlanner {
    private final String name;
    private final List<Task> tasks = new ArrayList<>();

    public WeeklyPlanner(String name) {
        this.name = name;
    }

    public Task addTask(String title, String description, int priority, DayOfWeek day) {
        Task task = new Task(title, description, priority, day);
        tasks.add(task);
        tasks.sort(Comparator.comparingInt(Task::getPriority).thenComparing(Task::getTitle));
        return task;
    }

    public Optional<Task> completeTask(String title) {
        String normalized = title.trim().toLowerCase(Locale.ROOT);
        return tasks.stream()
                .filter(task -> task.getTitle().toLowerCase(Locale.ROOT).equals(normalized))
                .findFirst()
                .map(task -> {
                    task.markCompleted();
                    return task;
                });
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public List<Task> getPendingTasks() {
        return tasks.stream().filter(task -> !task.isCompleted()).collect(Collectors.toUnmodifiableList());
    }

    public String buildSummary() {
        long done = tasks.stream().filter(Task::isCompleted).count();
        return String.format("%s - %d tareas creadas | %d pendientes | %d completadas",
                name,
                tasks.size(),
                tasks.size() - done,
                done);
    }
}

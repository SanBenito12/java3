package com.ilove.construccion.model;

import java.time.DayOfWeek;
import java.util.Objects;

/**
 * Representa una tarea sencilla que se planea completar durante la semana.
 */
public class Task {
    private final String title;
    private final String description;
    private final int priority; // 1 = alta, 3 = baja
    private final DayOfWeek targetDay;
    private boolean completed;

    public Task(String title, String description, int priority, DayOfWeek targetDay) {
        this.title = Objects.requireNonNull(title, "El título es obligatorio");
        this.description = description == null ? "" : description;
        if (priority < 1 || priority > 3) {
            throw new IllegalArgumentException("La prioridad debe ser un número entre 1 y 3");
        }
        this.priority = priority;
        this.targetDay = Objects.requireNonNull(targetDay, "El día objetivo es obligatorio");
        this.completed = false;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    public DayOfWeek getTargetDay() {
        return targetDay;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void markCompleted() {
        this.completed = true;
    }

    @Override
    public String toString() {
        return String.format("[%s] (%s) prioridad %d para %s - %s",
                completed ? "✔" : " ",
                title,
                priority,
                targetDay,
                description.isBlank() ? "sin descripción" : description);
    }
}

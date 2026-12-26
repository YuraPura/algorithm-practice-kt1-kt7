package learnhub.model;

/** Студент с уникальным номером и неотрицательным баллом. */
public record Student(int id, String name, int score) {
    /** Проверяет входные данные. */
    public Student {
        if (id <= 0 || name == null || name.isBlank() || score < 0) {
            throw new IllegalArgumentException("Неверные данные студента");
        }
    }
}

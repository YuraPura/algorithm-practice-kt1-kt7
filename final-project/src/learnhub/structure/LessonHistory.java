package learnhub.structure;

/** История уроков: возврат к предыдущему посещению за O(1). */
public class LessonHistory {
    private final MyStack<String> previous = new MyStack<>();
    private String current;

    /** Открывает урок и запоминает предыдущий. */
    public void visit(String lesson) {
        if (lesson == null || lesson.isBlank()) {
            throw new IllegalArgumentException("Название урока пустое");
        }
        if (current != null) {
            previous.push(current);
        }
        current = lesson;
    }

    /** Возвращает предыдущий урок или null, если возвращаться некуда. */
    public String back() {
        if (previous.isEmpty()) {
            return null;
        }
        current = previous.pop();
        return current;
    }

    /** Возвращает текущий урок. */
    public String current() {
        return current;
    }
}

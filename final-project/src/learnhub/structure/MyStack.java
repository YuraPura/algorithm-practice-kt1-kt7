package learnhub.structure;

/** Стек на собственном односвязном списке. */
public class MyStack<T> {
    private final SinglyLinkedList<T> items = new SinglyLinkedList<>();

    /** Добавляет элемент за O(1). */
    public void push(T value) {
        items.addFirst(value);
    }

    /** Снимает верхний элемент за O(1). */
    public T pop() {
        return items.removeFirst();
    }

    /** Проверяет, пуст ли стек. */
    public boolean isEmpty() {
        return items.size() == 0;
    }
}

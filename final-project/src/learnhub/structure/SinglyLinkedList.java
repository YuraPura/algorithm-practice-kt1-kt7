package learnhub.structure;

import java.util.NoSuchElementException;

/** Односвязный список с добавлением и удалением в начале за O(1). */
public class SinglyLinkedList<T> {
    private static class Node<T> {
        final T value;
        final Node<T> next;

        Node(T value, Node<T> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<T> head;
    private int size;

    /** Добавляет элемент в начало. */
    public void addFirst(T value) {
        head = new Node<>(value, head);
        size++;
    }

    /** Удаляет и возвращает первый элемент. */
    public T removeFirst() {
        if (head == null) {
            throw new NoSuchElementException("Список пуст");
        }
        T result = head.value;
        head = head.next;
        size--;
        return result;
    }

    /** Возвращает число элементов. */
    public int size() {
        return size;
    }
}

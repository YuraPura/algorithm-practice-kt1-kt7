package learnhub.structure;

import learnhub.model.Student;
import java.util.ArrayList;
import java.util.List;

/** Реестр студентов на обычном бинарном дереве поиска. */
public class StudentCatalog {
    private static class Node {
        final Student student;
        Node left;
        Node right;

        Node(Student student) {
            this.student = student;
        }
    }

    private Node root;

    /** Добавляет студента; повторный ID запрещён. */
    public void add(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Студент не указан");
        }
        if (root == null) {
            root = new Node(student);
            return;
        }
        Node node = root;
        while (true) {
            if (student.id() == node.student.id()) {
                throw new IllegalArgumentException("Такой ID уже есть");
            }
            if (student.id() < node.student.id()) {
                if (node.left == null) {
                    node.left = new Node(student);
                    return;
                }
                node = node.left;
            } else {
                if (node.right == null) {
                    node.right = new Node(student);
                    return;
                }
                node = node.right;
            }
        }
    }

    /** Ищет студента за O(h), где h - высота дерева. */
    public Student find(int id) {
        Node node = root;
        while (node != null) {
            if (id == node.student.id()) {
                return node.student;
            }
            node = id < node.student.id() ? node.left : node.right;
        }
        return null;
    }

    /** Возвращает студентов по возрастанию ID, обход in-order. */
    public List<Student> ordered() {
        List<Student> result = new ArrayList<>();
        MyStack<Node> stack = new MyStack<>();
        Node node = root;
        while (node != null || !stack.isEmpty()) {
            while (node != null) {
                stack.push(node);
                node = node.left;
            }
            node = stack.pop();
            result.add(node.student);
            node = node.right;
        }
        return result;
    }
}

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class Kt1 {
    public static class SinglyLinkedList<T> implements Iterable<T> {
        private static class Node<T> {
            T value;
            Node<T> next;
            Node(T value) {
                this.value = value;
            }
        }
        private Node<T> head;
        private Node<T> tail;
        private int size;
        public int size() {
            return size;
        }
        public void addFirst(T value) {
            Node<T> node = new Node<>(value);
            node.next = head;
            head = node;
            if (tail == null) tail = node;
            size++;
        }
        public void addLast(T value) {
            Node<T> node = new Node<>(value);
            if (tail == null) head = node;
            else tail.next = node;
            tail = node;
            size++;
        }
        public T first() {
            if (head == null) throw new NoSuchElementException("Empty list");
            return head.value;
        }
        public T removeFirst() {
            T value = first();
            head = head.next;
            if (head == null) tail = null;
            size--;
            return value;
        }
        public boolean contains(T value) {
            for (T item : this) {
                if (Objects.equals(item, value)) return true;
            }
            return false;
        }
        @Override
        public Iterator<T> iterator() {
            return new Iterator<>() {
                private Node<T> current = head;
                @Override
                public boolean hasNext() {
                    return current != null;
                }
                @Override
                public T next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    T value = current.value;
                    current = current.next;
                    return value;
                }
            };
        }
    }
    public static class MyStack<T> {
        private final SinglyLinkedList<T> items = new SinglyLinkedList<>();
        public void push(T value) {
            items.addFirst(value);
        }
        public T pop() {
            return items.removeFirst();
        }
        public T peek() {
            return items.first();
        }
        public int size() {
            return items.size();
        }
        public boolean isEmpty() {
            return size() == 0;
        }
    }
    public static boolean isBalanced(String expression) {
        MyStack<Character> stack = new MyStack<>();
        for (char c : expression.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                stack.push(c);
            } else if (c == ')' || c == ']' || c == '}') {
                char expected = switch (c) {
                    case ')' -> '(';
                    case ']' -> '[';
                    default -> '{';
                };
                if (stack.isEmpty() || stack.pop() != expected) return false;
            }
        }
        return stack.isEmpty();
    }
    private static int priority(char op) {
        if (op == '~') return 3;
        if (op == '*' || op == '/') return 2;
        return 1;
    }
    private static void apply(MyStack<Double> numbers, char op) {
        if (numbers.isEmpty()) throw new IllegalArgumentException("Missing operand");
        double b = numbers.pop();
        if (op == '~') {
            numbers.push(-b);
            return;
        }
        if (numbers.isEmpty()) throw new IllegalArgumentException("Missing operand");
        double a = numbers.pop();
        if (op == '/' && b == 0) throw new ArithmeticException("Division by zero");
        numbers.push(switch (op) {
            case '+' -> a + b;
            case '-' -> a - b;
            case '*' -> a * b;
            case '/' -> a / b;
            default -> throw new IllegalArgumentException("Unknown operator");
        });
    }
    public static double evaluate(String expression) {
        MyStack<Double> numbers = new MyStack<>();
        MyStack<Character> ops = new MyStack<>();
        boolean expectOperand = true;
        for (int i = 0; i < expression.length();) {
            char c = expression.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (expectOperand && (c == '-' || c == '+')) {
                if (c == '-') ops.push('~');
                i++;
                continue;
            }
            if (expectOperand && c == '(') {
                ops.push(c);
                i++;
                continue;
            }
            if (expectOperand && (Character.isDigit(c) || c == '.')) {
                int start = i++;
                while (i < expression.length() && (Character.isDigit(expression.charAt(i))
                        || expression.charAt(i) == '.')) i++;
                numbers.push(Double.parseDouble(expression.substring(start, i)));
                expectOperand = false;
                continue;
            }
            if (!expectOperand && c == ')') {
                while (!ops.isEmpty() && ops.peek() != '(') apply(numbers, ops.pop());
                if (ops.isEmpty()) throw new IllegalArgumentException("Unmatched parenthesis");
                ops.pop();
                i++;
                continue;
            }
            if (!expectOperand && "+-*/".indexOf(c) >= 0) {
                while (!ops.isEmpty() && ops.peek() != '(' && priority(ops.peek()) >= priority(c))
                    apply(numbers, ops.pop());
                ops.push(c);
                expectOperand = true;
                i++;
                continue;
            }
            throw new IllegalArgumentException("Invalid expression at " + i);
        }
        if (expectOperand) throw new IllegalArgumentException("Missing operand");
        while (!ops.isEmpty()) {
            char op = ops.pop();
            if (op == '(') throw new IllegalArgumentException("Unmatched parenthesis");
            apply(numbers, op);
        }
        if (numbers.size() != 1) throw new IllegalArgumentException("Invalid expression");
        return numbers.pop();
    }
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    static void empty(Runnable action) {
        try {
            action.run();
            throw new AssertionError();
        } catch (NoSuchElementException expected) {
        }
    }
    public static void test() {
        var list = new SinglyLinkedList<Integer>();
        empty(list::removeFirst);
        list.addFirst(1);
        check(list.removeFirst() == 1);
        empty(list::removeFirst);
        list.addLast(2);
        list.addFirst(1);
        list.addLast(3);
        int i = 1;
        for (int x : list) check(x == i++);
        check(list.contains(2) && !list.contains(4) && list.size() == 3);
        var stack = new MyStack<Integer>();
        empty(stack::pop);
        empty(stack::peek);
        stack.push(1);
        check(stack.pop() == 1);
        empty(stack::pop);
        stack.push(2);
        stack.push(3);
        check(stack.peek() == 3 && stack.pop() == 3 && stack.pop() == 2);
        check(isBalanced("(a+b)*[c-d]") && isBalanced("{[()()]}") && isBalanced(""));
        check(!isBalanced("([)]") && !isBalanced("((a+b)") && !isBalanced(")"));
        check(evaluate("3+4*2") == 11 && evaluate("(3+4)*2") == 14);
        check(evaluate("10/2-3") == 2 && evaluate("2*(3+(4-1))") == 12);
        check(evaluate("-2.5 * -(3+1)") == 10);
        try { evaluate("5/0"); throw new AssertionError(); } catch (ArithmeticException expected) {}
        try { evaluate("2+"); throw new AssertionError(); } catch (IllegalArgumentException expected) {}
    }
    public static void main(String[] args) {
        test();
        System.out.println("KT1 tests passed");
        if (args.length > 0) {
            String expression = String.join(" ", args);
            System.out.println("Balanced: " + isBalanced(expression));
            try { System.out.println("Value: " + evaluate(expression)); }
            catch (RuntimeException e) { System.out.println(e.getMessage()); }
        }
    }
}

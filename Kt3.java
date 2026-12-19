import java.util.ArrayList;
import java.util.List;

public class Kt3 {
    public static class BinarySearchTree {
        private static class TreeNode {
            int value; TreeNode left, right;
            TreeNode(int value) { this.value = value; }
        }
        private TreeNode root;
        public void insert(int value) { root = insert(root, value); }
        private TreeNode insert(TreeNode n, int v) {
            if (n == null) return new TreeNode(v);
            if (v < n.value) n.left = insert(n.left,v);
            else if (v > n.value) n.right = insert(n.right,v);
            return n;
        }
        public boolean contains(int v) {
            TreeNode n = root;
            while (n != null) {
                if (n.value == v) return true;
                n = v < n.value ? n.left : n.right;
            }
            return false;
        }
        public void remove(int v) { root = remove(root,v); }
        private TreeNode remove(TreeNode n, int v) {
            if (n == null) return null;
            if (v < n.value) n.left = remove(n.left,v);
            else if (v > n.value) n.right = remove(n.right,v);
            else {
                if (n.left == null) return n.right;
                if (n.right == null) return n.left;
                TreeNode successor = n.right;
                while (successor.left != null) successor = successor.left;
                n.value = successor.value;
                n.right = remove(n.right,n.value);
            }
            return n;
        }
        private void inOrder(TreeNode node, List<Integer> result) {
            if (node == null) return;
            inOrder(node.left, result);
            result.add(node.value);
            inOrder(node.right, result);
        }
        private void preOrder(TreeNode node, List<Integer> result) {
            if (node == null) return;
            result.add(node.value);
            preOrder(node.left, result);
            preOrder(node.right, result);
        }
        private void postOrder(TreeNode node, List<Integer> result) {
            if (node == null) return;
            postOrder(node.left, result);
            postOrder(node.right, result);
            result.add(node.value);
        }
        public List<Integer> inOrderTraversal() {
            List<Integer> result = new ArrayList<>();
            inOrder(root, result);
            return result;
        }
        public List<Integer> preOrderTraversal() {
            List<Integer> result = new ArrayList<>();
            preOrder(root, result);
            return result;
        }
        public List<Integer> postOrderTraversal() {
            List<Integer> result = new ArrayList<>();
            postOrder(root, result);
            return result;
        }
    }
    public static void main(String[] args) {
        var tree = new BinarySearchTree();
        var reference = new java.util.TreeSet<Integer>();
        for (int x : new int[]{8,4,12,2,6,10,14,6}) {
            tree.insert(x); reference.add(x);
            Kt1.check(tree.inOrderTraversal().equals(new ArrayList<>(reference)));
        }
        Kt1.check(tree.preOrderTraversal().equals(List.of(8,4,2,6,12,10,14)));
        Kt1.check(tree.postOrderTraversal().equals(List.of(2,6,4,10,14,12,8)));
        for (int x : new int[]{2,4,8,99,6,10,12,14}) {
            tree.remove(x); reference.remove(x);
            Kt1.check(!tree.contains(x) && tree.inOrderTraversal().equals(new ArrayList<>(reference)));
        }
        System.out.println("KT3 tests passed");
    }
}

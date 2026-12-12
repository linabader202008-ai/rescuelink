public class BinarySearchTree {

    private class Node {

        Beneficiary data;
        Node left;
        Node right;

        public Node(Beneficiary data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }

    private Node root;

    public BinarySearchTree() {
        root = null;

    }

    public boolean isEmpty() {
        return root == null;
    }

    public void insert(Beneficiary data) {

        root = insertRec(root, data);

    }

    private Node insertRec(Node node, Beneficiary data) {
        if (node == null) {

            return new Node(data);

        }
        if (data.id() == node.data.id()) return node;
        if (data.id() > node.data.id()) {
            node.right = insertRec(node.right, data);
        }

        if (data.id() < node.data.id()) {
            node.left = insertRec(node.left, data);
        }
        return node;

    }

    public Beneficiary search(int id) {
        Node node = root;
        while (node != null) {
            if (id == node.data.id()) return node.data;
            node = id < node.data.id() ? node.left : node.right;
        }
        return null;
    }

    public String traverse(int order) {
        StringBuilder result = new StringBuilder();
        visit(root, order, result);
        return isEmpty() ? "(empty)" : result.toString().trim();
    }

    private void visit(Node node, int order, StringBuilder result) {
        if (node == null) return;
        if (order == 2) result.append(node.data.id()).append(' ');
        visit(node.left, order, result);
        if (order == 1) result.append(node.data.id()).append(' ');
        if (order == 4) result.append(node.data).append('\n');
        visit(node.right, order, result);
        if (order == 3) result.append(node.data.id()).append(' ');
    }
}

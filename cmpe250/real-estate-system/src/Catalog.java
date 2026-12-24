import java.io.IOException;

final class Catalog {
    private AVLNode root;
    private int count;

    int size() {
        return count;
    }

    void add(House house) {
        root = insert(root, house);
        count++;
    }

    void remove(House house) {
        root = delete(root, house);
        count--;
    }

    // inorder traversal gives price, size and listing-time order
    private int compare(House a, House b) {
        if (a.price != b.price) {
            return a.price < b.price ? -1 : 1;
        }
        if (a.size != b.size) {
            return a.size > b.size ? -1 : 1;
        }
        if (a.order == b.order) {
            return 0;
        }
        return a.order < b.order ? -1 : 1;
    }

    private int height(AVLNode node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(AVLNode node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private AVLNode rotateRight(AVLNode node) {
        AVLNode top = node.left;
        node.left = top.right;
        top.right = node;
        updateHeight(node);
        updateHeight(top);
        return top;
    }

    private AVLNode rotateLeft(AVLNode node) {
        AVLNode top = node.right;
        node.right = top.left;
        top.left = node;
        updateHeight(node);
        updateHeight(top);
        return top;
    }

    // deletion may require balancing at several ancestors
    private AVLNode balance(AVLNode node) {
        updateHeight(node);
        int difference = height(node.left) - height(node.right);
        if (difference > 1) {
            if (height(node.left.left) < height(node.left.right)) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (difference < -1) {
            if (height(node.right.right) < height(node.right.left)) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private AVLNode insert(AVLNode node, House house) {
        if (node == null) {
            return new AVLNode(house);
        }
        if (compare(house, node.house) < 0) {
            node.left = insert(node.left, house);
        } else {
            node.right = insert(node.right, house);
        }
        return balance(node);
    }

    private AVLNode delete(AVLNode node, House house) {
        if (node == null) {
            return null;
        }
        int comparison = compare(house, node.house);
        if (comparison < 0) {
            node.left = delete(node.left, house);
        } else if (comparison > 0) {
            node.right = delete(node.right, house);
        } else {
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            AVLNode successor = node.right;
            while (successor.left != null) {
                successor = successor.left;
            }
            // copy the reference, never overwrite the house snapshot identity
            node.house = successor.house;
            node.right = delete(node.right, successor.house);
        }
        return balance(node);
    }

    void search(SearchSession session, int maxPrice, int minSize, Output output)
            throws IOException {
        int found = 0;
        for (int priority = 1; priority <= 4 && found < session.results.length; priority++) {
            found = collect(root, session, maxPrice, minSize, priority, found, output);
        }
    }

    private int collect(AVLNode node, SearchSession session, int maxPrice, int minSize,
                        int priority, int found, Output output) throws IOException {
        if (node == null || found == session.results.length) {
            return found;
        }
        House house = node.house;
        boolean withinBudget = priority <= 2;
        // the price ordering can exclude one whole side of the bst
        if (withinBudget && house.price > maxPrice) {
            return collect(node.left, session, maxPrice, minSize, priority, found, output);
        }
        if (!withinBudget && house.price <= maxPrice) {
            return collect(node.right, session, maxPrice, minSize, priority, found, output);
        }
        found = collect(node.left, session, maxPrice, minSize, priority, found, output);
        if (found == session.results.length) {
            return found;
        }
        boolean meetsSize = house.size >= minSize;
        if (meetsSize == (priority == 1 || priority == 3)) {
            session.results[found] = house;
            session.versions[found] = house.version;
            found++;
            output.write(house.id);
            output.write(' ');
            output.write(house.price);
            output.write(' ');
            output.write(house.size);
            output.write(" P");
            output.write(priority);
            output.write('\n');
        }
        return collect(node.right, session, maxPrice, minSize, priority, found, output);
    }

    long totalPrice(int maxPrice, int minSize) {
        return totalPrice(root, maxPrice, minSize);
    }

    private long totalPrice(AVLNode node, int maxPrice, int minSize) {
        if (node == null) {
            return 0;
        }
        if (node.house.price > maxPrice) {
            return totalPrice(node.left, maxPrice, minSize);
        }
        long sum = totalPrice(node.left, maxPrice, minSize)
                + totalPrice(node.right, maxPrice, minSize);
        if (node.house.size >= minSize) {
            sum += node.house.price;
        }
        return sum;
    }
}

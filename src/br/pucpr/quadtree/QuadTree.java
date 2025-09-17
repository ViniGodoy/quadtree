package br.pucpr.quadtree;

import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class QuadTree<T extends AxisAlignable> {
    public static final double MIN_SIZE = 15.0;

    private static class QuadNode<T extends AxisAlignable> {
        private final Rectangle2D bounds;
        private QuadNode<T>[] children;

        private List<T> objects;

        public QuadNode(Rectangle2D bounds) {
            this.bounds = bounds;
        }

        private boolean hasMinimumSize() {
            return bounds.getWidth() <= MIN_SIZE || bounds.getHeight() <= MIN_SIZE;
        }

        private void subdivide() {
            var hw = bounds.getWidth() / 2.0;
            var hh = bounds.getHeight() / 2.0;

            Rectangle2D NW = new Rectangle2D.Double(
                    bounds.getMinX(), bounds.getMinY(), hw, hh);
            Rectangle2D NE = new Rectangle2D.Double(
                    bounds.getMinX() + hw, bounds.getMinY(), hw, hh);
            Rectangle2D SW = new Rectangle2D.Double(
                    bounds.getMinX(), bounds.getMinY() + hh, hw, hh);
            Rectangle2D SE = new Rectangle2D.Double(
                    bounds.getMinX() + hw, bounds.getMinY() + hh, hw, hh);

            children = new QuadNode[4];
            children[0] = new QuadNode<>(NW);
            children[1] = new QuadNode<>(NE);
            children[2] = new QuadNode<>(SW);
            children[3] = new QuadNode<>(SE);

            for (var child : children) {
                child.add(objects.getFirst());
            }
            objects = null;
        }

        public void add(T object) {
            //Does not intersect? So can't add.
            if (!object.intersects(bounds)) {
                return;
            }

            //If intersects and hold no objects, add the object
            if (isEmpty()) {
                objects = new ArrayList<>();
                objects.add(object);
                return;
            }

            //A minimum sized node will hold any number of objects
            if (objects != null && hasMinimumSize()) {
                objects.add(object);
                return;
            }

            //If it has no children and a second object is added, subdivide
            if (children == null) {
                subdivide();
            }

            //Add the object to the children
            for (var child : children) {
                child.add(object);
            }
        }

        public void find(Rectangle2D area, Set<T> result) {
            if (!bounds.intersects(area)) {
                return;
            }

            //If there are objects in this node, test if they colide.
            if (objects != null) {
                result.addAll(objects.stream()
                        .filter(nodeObject -> nodeObject.intersects(area))
                        .toList()
                );
                return;
            }

            //Otherwise, find if the children have colliding objects.
            if (children != null) {
                for (var child : children) {
                    child.find(area, result);
                }
            }
        }

        public void debugFind(Rectangle2D area, Set<T> result, List<Rectangle2D> tested, List<Rectangle2D> hit) {
            if (!bounds.intersects(area)) {
                tested.add(bounds);
                return;
            }
            hit.add(bounds);

            //If there are objects in this node, test if they colide.
            if (objects != null) {
                result.addAll(objects.stream()
                        .filter(nodeObject -> nodeObject.intersects(area))
                        .toList()
                );
                return;
            }

            //Otherwise, find if the children have colliding objects.
            if (children != null) {
                for (var child : children) {
                    child.debugFind(area, result, tested, hit);
                }
            }
        }

        public void remove(T object) {
            if (objects != null) {
                objects.remove(object);
                if (objects.isEmpty()) {
                    objects = null;
                }
            }

            if (children != null) {
                for (var child : children) {
                    child.remove(object);
                }

                var objs = list();
                if (objs.size() <= 1) {
                    children = null;

                    objects = new ArrayList<>();
                    objects.addAll(objs);
                }
            }
        }

        public void getNodeBounds(List<Rectangle2D> nodeBounds) {
            nodeBounds.add(bounds);
            if (children != null) {
                for (var child : children) {
                    child.getNodeBounds(nodeBounds);
                }
            }
        }

        public Set<T> list() {
            var result = new HashSet<T>();
            list(result);
            return result;
        }

        private void list(Set<T> values) {
            if (objects != null) {
                values.addAll(objects);
            }

            if (children != null) {
                for (var child : children) {
                    child.list(values);
                }
            }
        }

        public boolean isEmpty() {
            return objects == null && children == null;
        }
    }

    private final QuadNode<T> root;

    public QuadTree(Rectangle2D bounds) {
        root = new QuadNode<>(bounds);
    }

    public void add(T object) {
        root.add(object);
    }

    public void remove(T object) {
        root.remove(object);
    }

    public Set<T> findCollisions(Rectangle2D area) {
        var result = new HashSet<T>();
        root.find(area, result);
        return result;
    }

    public void debugFindCollisions(Rectangle2D area, List<Rectangle2D> tested, List<Rectangle2D> hit) {
        root.debugFind(area, new HashSet<>(), tested, hit);
    }


    public List<Rectangle2D> getNodeBounds() {
        var nodeBounds = new ArrayList<Rectangle2D>();
        root.getNodeBounds(nodeBounds);
        return nodeBounds;
    }

    public Set<T> list() {
        return root.list();
    }
}

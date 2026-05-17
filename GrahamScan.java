import java.util.Comparator;
import java.util.Stack;

import java.util.Arrays;
import java.util.ArrayList;

public class GrahamScan {

    public static long iterations = 0;

    static Point p0;

    static long distSq(Point p1, Point p2) {
        iterations++;

        long dx = p1.x - p2.x;
        long dy = p1.y - p2.y;

        return dx * dx + dy * dy;
    }

    static int orientation(Point p, Point q, Point r) {
        iterations++;

        long val = (long)(q.y - p.y) * (r.x - q.x)
                - (long)(q.x - p.x) * (r.y - q.y);

        if (val == 0)
            return 0;

        return (val > 0) ? 1 : 2;
    }

    static Comparator<Point> polarOrder = (p1, p2) -> {

        if (p1.x == p2.x && p1.y == p2.y)
            return 0;

        int o = orientation(p0, p1, p2);

        if (o == 0) {

            long d1 = distSq(p0, p1);
            long d2 = distSq(p0, p2);

            return Long.compare(d1, d2);
        }

        return (o == 2) ? -1 : 1;
    };

    static Point nextToTop(Stack<Point> stack) {

        Point top = stack.pop();

        Point result = stack.peek();

        stack.push(top);

        return result;
    }

    public static List<Point> convexHull(Point[] points) {

        int n = points.length;

        if (n < 3)
            return Arrays.asList(points);

        int min = 0;

        for (int i = 1; i < n; i++) {

            iterations++;

            if (points[i].y < points[min].y ||
                    (points[i].y == points[min].y &&
                            points[i].x < points[min].x)) {

                min = i;
            }
        }

        Point temp = points[0];
        points[0] = points[min];
        points[min] = temp;

        p0 = points[0];

        Arrays.sort(points, 1, n, polarOrder);

        ArrayList<Point> filtered = new ArrayList<>();

        filtered.add(points[0]);

        for (int i = 1; i < n; i++) {

            while (i < n - 1 &&
                    orientation(p0, points[i], points[i + 1]) == 0) {

                i++;
            }

            filtered.add(points[i]);
        }

        if (filtered.size() < 3)
            return filtered;

        Stack<Point> stack = new Stack<>();

        stack.push(filtered.get(0));
        stack.push(filtered.get(1));
        stack.push(filtered.get(2));

        for (int i = 3; i < filtered.size(); i++) {

            iterations++;

            while (stack.size() > 1 &&
                    orientation(
                            nextToTop(stack),
                            stack.peek(),
                            filtered.get(i)
                    ) != 2) {

                iterations++;

                stack.pop();
            }

            stack.push(filtered.get(i));
        }

        return new ArrayList<>(stack);
    }
}
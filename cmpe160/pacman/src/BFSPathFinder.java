// Name: Ali ULUSU
// ID: 2024400312

import java.util.ArrayList;

public class BFSPathFinder {

    // Compute shortest path from start to goal using BFS on the map grid.
    public ArrayList<Position> getFullShortestPath(Position start, Position goal, MapData mapData) {
        // If start equals goal, return list with only start
        if (start.equals(goal)) {
            ArrayList<Position> path = new ArrayList<>();
            path.add(start);
            return path;
        }

        int rows = mapData.getRows();
        int cols = mapData.getCols();

        boolean[][] visited = new boolean[rows][cols];
        Position[][] parentMap = new Position[rows][cols];

        Queue<Position> queue = new Queue<>();

        visited[start.getRow()][start.getCol()] = true;
        queue.enqueue(start);

        // Fixed neighbor order: UP, DOWN, LEFT, RIGHT
        int[] dRow = {-1, 1, 0, 0};
        int[] dCol = {0, 0, -1, 1};

        boolean found = false;

        while (!queue.isEmpty()) {
            Position current = queue.dequeue();

            if (current.equals(goal)) {
                found = true;
                break;
            }

            for (int i = 0; i < 4; i++) {
                int nRow = current.getRow() + dRow[i];
                int nCol = current.getCol() + dCol[i];

                if (mapData.isValidMove(nRow, nCol) && !visited[nRow][nCol]) {
                    visited[nRow][nCol] = true;
                    parentMap[nRow][nCol] = current;
                    queue.enqueue(new Position(nRow, nCol));
                }
            }
        }

        if (!found) {
            return null;
        }

        // Reconstruct path from goal back to start
        ArrayList<Position> path = new ArrayList<>();
        Position current = goal;
        while (current != null && !current.equals(start)) {
            path.add(current);
            current = parentMap[current.getRow()][current.getCol()];
        }
        path.add(start);

        // Reverse to get path from start to goal
        java.util.Collections.reverse(path);
        return path;
    }
}

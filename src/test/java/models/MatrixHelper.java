// Пока не используется, если будет время сделать drag&drop вернусь к этому.
package models;

public class MatrixHelper {
    private final int[][] matrix;
    private final int size;

    public MatrixHelper(int size) {
        this.size = size;
        this.matrix = new int[size][size];
    }

    public void placeShip(int deckCount, int x, int y, String direction) {
        for (int i = 0; i < deckCount; i++) {
            if (direction.equals("horizontal")) {
                matrix[y][x + i] = deckCount;
            } else {
                matrix[y + i][x] = deckCount;
            }
        }
    }

    public String toJsonString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < size; i++) {
            sb.append("[");
            for (int j = 0; j < size; j++) {
                sb.append(matrix[i][j]);
                if (j < size - 1) sb.append(",");
            }
            sb.append("]");
            if (i < size - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    public int[][] getMatrix() {
        return matrix;
    }

    public int getSize() {
        return size;
    }
}
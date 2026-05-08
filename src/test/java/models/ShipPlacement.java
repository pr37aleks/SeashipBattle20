// аналогично предыдущей модели
package models;

public class ShipPlacement {
    private int deckCount;
    private int startX;
    private int startY;
    private String direction;

    public ShipPlacement(int deckCount, int startX, int startY, String direction) {
        this.deckCount = deckCount;
        this.startX = startX;
        this.startY = startY;
        this.direction = direction;
    }

    public static ShipPlacement getDefaultPlacement5x5() {
        return new ShipPlacement(3, 0, 4, "horizontal");
    }

    // Getters and Setters
    public int getDeckCount() { return deckCount; }
    public void setDeckCount(int deckCount) { this.deckCount = deckCount; }
    public int getStartX() { return startX; }
    public void setStartX(int startX) { this.startX = startX; }
    public int getStartY() { return startY; }
    public void setStartY(int startY) { this.startY = startY; }
    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }
}
package project.map;

import java.awt.Rectangle;

public class Platform extends Rectangle {
	public int id;
	
	public Platform(int id, int x, int y, int width, int height) {
		super(x, y, width, height);
		this.id = id;
	}
    public int getId() {
        return id;
    }
}

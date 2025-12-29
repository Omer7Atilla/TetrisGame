package tet;

import java.awt.*;

class Block {
	int x, y;
	Color color;
	int[][] shapeMatrix;
	
	public Block(int[][] shapeMatrix, Color color) {
		this.shapeMatrix = shapeMatrix;
		this.color = color;
	}
	
	public Block(Block block) {
		this.x = block.x;
		this.y = block.y;
		this.color = block.color;
		
		int rows = block.shapeMatrix.length;
		int cols = block.shapeMatrix[0].length;
		this.shapeMatrix = new int[rows][cols];
		
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				this.shapeMatrix[i][j] = block.shapeMatrix[i][j];
			}
		}
	}
	
	public void draw(Graphics g, int cellSize, int offsetX, int offsetY) {
		for (int row = 0; row < shapeMatrix.length; row++) {
			for (int col = 0; col < shapeMatrix[0].length; col++) {
				if (shapeMatrix[row][col] == 1) {
					int drawX = (x + col) * cellSize + offsetX;
					int drawY = (y + row) * cellSize + offsetY;
					g.setColor(color);
					g.fillRect(drawX, drawY, cellSize, cellSize);
					g.setColor(color.brighter());
					g.fillRect(drawX, drawY, cellSize, 2);
					g.fillRect(drawX, drawY, 2, cellSize);
					g.setColor(color.darker());
					g.fillRect(drawX, drawY + cellSize - 2, cellSize, 2);
					g.fillRect(drawX + cellSize - 2, drawY, 2, cellSize);
					g.drawRect(drawX, drawY, cellSize, cellSize);
				}
			}
		}
	}
	
	public void moveLeft() {
		this.x--;
	}
	
	public void moveRight() {
		this.x++;
	}
	
	public void moveDown() {
		this.y++;
	}
	
	public void rotate() {
		int rows = shapeMatrix.length;
		int cols = shapeMatrix[0].length;
		int[][] rotatedShape = new int[cols][rows];
		
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				rotatedShape[j][rows - i - 1] = shapeMatrix[i][j];
			}
		}
		
		shapeMatrix = rotatedShape;
	}
}

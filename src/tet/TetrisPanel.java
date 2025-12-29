package tet;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import javax.swing.*;
import javax.sound.sampled.*;

class TetrisPanel extends JPanel implements KeyListener, ActionListener{
	private Clip backGroundMusic;
	ArrayList<BlockType> blockBag;
	private Random randomSel;
	private int level = 1;
	private boolean showLevelUp = false;
	private long startTime;
	private Block nextBlock;
	private Font tetrisFont;
	private boolean gameOver = false;
	private int score = 0;
	private int clearedLines = 0;
	private int dropSpeed = 1000;
	int gravityCounter;
	Timer gameLoop;
	final int CELL_SIZE;
	final int GRID_WIDTH = 10;
	final int GRID_HEIGHT = 20;
	final int GRID_X_OFFSET;
	final int GRID_Y_OFFSET;
	private Color[][] grid = new Color[GRID_HEIGHT][GRID_WIDTH];
	private Block currentBlock;
	private Random random = new Random();
	
	TetrisPanel(int screenWidth, int screenHeight){
		gameLoop = new Timer(16, this);
		gameLoop.start();
		blockBag = new ArrayList<BlockType>(Arrays.asList(BlockType.values()));
		Collections.shuffle(blockBag);
		gravityCounter = 0;
		CELL_SIZE = Math.min(screenWidth / (GRID_WIDTH + 10), screenHeight / (GRID_HEIGHT + 2));
		GRID_X_OFFSET = (screenWidth - (GRID_WIDTH * CELL_SIZE))/2;
		GRID_Y_OFFSET = (screenHeight - (GRID_HEIGHT * CELL_SIZE))/2;
		this.setBackground(Color.BLACK);
		loadCustomFont("TetrisFont.otf");
		startTime = System.currentTimeMillis();
		loadMusic("TetrisThemeMusic.wav");
		if (backGroundMusic != null) {
			backGroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
		}
		createRandomBlock();
	}
	
	private void loadMusic(String fileName) {
		try {
			InputStream is = getClass().getResourceAsStream("/res/"+fileName);
			
			if (is == null) {
				System.err.println("Could not find the file: "+fileName);
				return;
			}
			
			AudioInputStream audioStream = AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(is));
			backGroundMusic = AudioSystem.getClip();
			backGroundMusic.open(audioStream);
		}catch (Exception e) {
			e.printStackTrace();
			System.err.println("Could not play the file!");
		}
	}
	
	private void loadCustomFont(String fontFileName) {
		// TODO Auto-generated method stub
		try {
			InputStream is = getClass().getResourceAsStream("/res/"+fontFileName);
			if (is != null) {
				tetrisFont = Font.createFont(Font.TRUETYPE_FONT, is);
				GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
				ge.registerFont(tetrisFont);
				tetrisFont = tetrisFont.deriveFont(Font.BOLD, 20f);
			}else {
				tetrisFont = new Font("Arial", Font.BOLD, 20);
				System.err.println("Font could not find: "+fontFileName);
			}
		}catch(Exception e) {
			e.printStackTrace();
			tetrisFont = new Font("Arial", Font.BOLD, 20);
		}
	}

	private void createRandomBlock() {
		// TODO Auto-generated method stub
		if (blockBag.isEmpty()) {
			blockBag.addAll(Arrays.asList(BlockType.values()));
			Collections.shuffle(blockBag);
		}
		
		BlockType nextType = blockBag.remove(0);
		
		if (nextBlock == null) {
			currentBlock = new Block(nextType.shape, nextType.color);
			nextType = blockBag.remove(0);
			nextBlock = new Block(nextType.shape, nextType.color);
		}else {
			currentBlock = nextBlock;
			nextBlock = new Block(nextType.shape, nextType.color);
		}
		
		currentBlock.x = (GRID_WIDTH - currentBlock.shapeMatrix[0].length)/2;
		currentBlock.y = 0;
		
		if(!isValidMove(currentBlock, currentBlock.x, currentBlock.y)) {
			gameLoop.stop();
			gameOver = true;
		}
	}

	@Override
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.setColor(Color.WHITE);
		
		for (int x = 0; x <= GRID_WIDTH; x++) {
			g.drawLine(GRID_X_OFFSET + x * CELL_SIZE, GRID_Y_OFFSET, GRID_X_OFFSET + x * CELL_SIZE, GRID_Y_OFFSET + GRID_HEIGHT * CELL_SIZE);
		}
		for (int y = 0; y <= GRID_HEIGHT; y++) {
			g.drawLine(GRID_X_OFFSET, GRID_Y_OFFSET + y * CELL_SIZE, GRID_X_OFFSET + GRID_WIDTH * CELL_SIZE, GRID_Y_OFFSET + y * CELL_SIZE);
		}
		
		for (int i = 0; i < GRID_HEIGHT; i++) {
			for (int j = 0; j < GRID_WIDTH; j++) {
				if (grid[i][j] != null) {
					g.setColor(grid[i][j]);
					g.fillRect(GRID_X_OFFSET + j * CELL_SIZE, GRID_Y_OFFSET + i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
				}
			}
		}
		
		if (currentBlock != null) {
			currentBlock.draw(g, CELL_SIZE, GRID_X_OFFSET, GRID_Y_OFFSET);
		}
		
		if (nextBlock != null) {
			g.setColor(Color.WHITE);
			g.setFont(tetrisFont);
			g.drawString("NEXT ", GRID_WIDTH * CELL_SIZE - 300, 100);
			nextBlock.draw(g, CELL_SIZE, GRID_WIDTH * CELL_SIZE - 300, 120);
		}
		
		g.setColor(Color.WHITE);
		g.setFont(tetrisFont);//new Font("Arial", Font.BOLD, 20)
		g.drawString("SCORE "+score, 20, 30);
		g.drawString("LINES "+clearedLines, 20, 50);
		long elapsedTime = (System.currentTimeMillis() - startTime) / 1000;
		long minutes = elapsedTime / 60;
		long seconds = elapsedTime % 60;
		String timeString = String.format("%02d:%02d", minutes, seconds);
		g.drawString("TIME " + timeString, 200, 90);
		
		if (showLevelUp) {
			g.setColor(Color.WHITE);
			g.setFont(tetrisFont.deriveFont(40f));
			String levelUpText = "LEVEL " + level;
			FontMetrics fm = g.getFontMetrics();
			int x = (getWidth() - fm.stringWidth(levelUpText))/2;
			int y = (getHeight() - fm.getHeight())/2 + fm.getAscent();
			g.drawString(levelUpText, x, y);
		}
		
		if (gameOver) {
			g.setColor(Color.WHITE);
			g.setFont(tetrisFont);//new Font("Arial", Font.BOLD, 20)
			g.drawString("GAME OVER", GRID_WIDTH / 2 * CELL_SIZE - 100, GRID_HEIGHT / 2 * CELL_SIZE);
		}
		
	}

	public Block getCurrentBlock() {
		return currentBlock;
	}

	public void setCurrentBlock(Block currentBlock) {
		this.currentBlock = currentBlock;
	}

	@Override
	public void keyTyped(KeyEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void keyPressed(KeyEvent e) {
		// TODO Auto-generated method stub
		if (e.getKeyCode() == KeyEvent.VK_LEFT) {
			if (isValidMove(currentBlock, currentBlock.x - 1, currentBlock.y)) {
				currentBlock.moveLeft();
			}
		}
		if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
			if (isValidMove(currentBlock, currentBlock.x + 1, currentBlock.y)) {
				currentBlock.moveRight();;
			}
		}
		if (e.getKeyCode() == KeyEvent.VK_UP) {
			return;
		}
		if (e.getKeyCode() == KeyEvent.VK_DOWN) {
			if (isValidMove(currentBlock, currentBlock.x, currentBlock.y + 1)) {
				currentBlock.moveDown();
			}
		}
		if (e.getKeyCode() == KeyEvent.VK_SPACE) {
			Block rotated = new Block(currentBlock);
			rotated.rotate();
			if (isValidMove(rotated, rotated.x, rotated.y)) {
				currentBlock.rotate();
			}
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		gravityCounter++;
		if (gravityCounter * gameLoop.getDelay() >= dropSpeed) {
			if (isValidMove(currentBlock, currentBlock.x, currentBlock.y + 1)) {
				currentBlock.moveDown();
			}else {
				placeBlock();
				checkLines();
				createRandomBlock();
			}
			gravityCounter = 0;
		}
		repaint();
	}

	private void placeBlock() {
		// TODO Auto-generated method stub
		for (int i = 0; i < currentBlock.shapeMatrix.length; i++) {
			for (int j = 0; j < currentBlock.shapeMatrix[i].length; j++) {
				if (currentBlock.shapeMatrix[i][j] == 1) {
					grid[currentBlock.y + i][currentBlock.x + j] = currentBlock.color;
				}
			}
		}
	}

	public int getDropSpeed() {
		return dropSpeed;
	}

	public void setDropSpeed(int dropSpeed) {
		this.dropSpeed = dropSpeed;
	}
	
	public boolean isValidMove(Block block, int newX, int newY) {
		for (int row = 0; row < block.shapeMatrix.length; row++) {
			for (int col = 0; col < block.shapeMatrix[row].length; col++) {
				if (block.shapeMatrix[row][col] == 1) {
					int testX = newX + col;
					int testY = newY + row;
					
					if (testX < 0 || testX >= GRID_WIDTH || testY < 0 || testY >= GRID_HEIGHT) {
						return false;
					}
					if (grid[testY][testX] != null) {
						return false;
					}
				}
			}
		}
		
		return true;
	}
	
	public void checkLines() {
		for (int r = GRID_HEIGHT - 1; r >= 0; r--) {
			boolean isLineFull = true;
			for (int c = 0; c < GRID_WIDTH; c++) {
				if (grid[r][c] == null) {
					isLineFull = false;
					break;
				}
			}
			if (isLineFull) {
				clearedLines++;
				score +=100;
				if (dropSpeed > 100) {
	 dropSpeed -= 5;
	 }
				
				if (clearedLines%5 == 0 && clearedLines != 0) {
					level++;
					if (dropSpeed > 100) {
						dropSpeed -= 25;
					}
					showLevelUp = true;
					
					if (backGroundMusic != null) {
						backGroundMusic.stop();
					}
					
					String musicFile = "";
					switch(level) {
					case 1:
						musicFile = "TetrisThemeMusic.wav";
						break;
					case 2:
						musicFile = "TetrisThemeSpeed1.wav";
						break;
					case 3:
						musicFile = "TetrisThemeSpeed2.wav";
						break;
					case 4:
						musicFile = "TetrisThemeSpeed3.wav";
						break;
					default:
						musicFile = "TetrisThemeSpeed4.wav";
						break;
					}
					
					if (!musicFile.isEmpty()) {
						loadMusic(musicFile);
						if (backGroundMusic != null) {
							backGroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
						}
					}
					
					Timer levelUpTimer = new Timer(2000, new ActionListener() {
						@Override
						public void actionPerformed(ActionEvent e) {
							showLevelUp = false;
							
							((Timer)e.getSource()).stop();
						}
					});
					levelUpTimer.setRepeats(false);
					levelUpTimer.start();
				}
				
				for (int i = r; i > 0; i--) {
					for (int j = 0; j < GRID_WIDTH; j++) {
						grid[i][j] = grid[i-1][j];
					}
				}
				for (int j = 0; j < GRID_WIDTH; j++) {
					grid[0][j] = null;
				}
				r = GRID_HEIGHT;
			}
		}
		
	}
	
	public void resetGame() {
		score = 0;
		clearedLines = 0;
		level = 1;
		dropSpeed = 1000;
		gameOver = false;
		
		for (int i=0; i < GRID_HEIGHT; i++) {
			for (int j=0; j < GRID_WIDTH; j++) {
				grid[i][j] = null;
			}
		}
		
		createRandomBlock();
		gameLoop.start();
	}
	
	public Color[][] getGrid() {
		return grid;
	}

	public void setGrid(Color[][] grid) {
		this.grid = grid;
	}

	public int getClearedLines() {
		return clearedLines;
	}

	public void setClearedLines(int clearedLines) {
		this.clearedLines = clearedLines;
	}

	public boolean isGameOver() {
		return gameOver;
	}

	public void setGameOver(boolean gameOver) {
		this.gameOver = gameOver;
	}

	public Font getTetrisFont() {
		return tetrisFont;
	}

	public void setTetrisFont(Font tetrisFont) {
		this.tetrisFont = tetrisFont;
	}

	public Block getNextBlock() {
		return nextBlock;
	}

	public void setNextBlock(Block nextBlock) {
		this.nextBlock = nextBlock;
	}

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}

	public boolean isShowLevelUp() {
		return showLevelUp;
	}

	public void setShowLevelUp(boolean showLevelUp) {
		this.showLevelUp = showLevelUp;
	}

	public Random getRandomSel() {
		return randomSel;
	}

	public void setRandomSel(Random randomSel) {
		this.randomSel = randomSel;
	}

	public Clip getBackGroundMusic() {
		return backGroundMusic;
	}

	public void setBackGroundMusic(Clip backGroundMusic) {
		this.backGroundMusic = backGroundMusic;
	}
}
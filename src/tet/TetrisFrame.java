package tet;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

class TetrisFrame extends JFrame implements ActionListener{
	TetrisPanel panel;
	JMenuBar menuBar;
	JMenu retry;
	JMenu quit;
	JMenu help;
	JMenuItem exit;
	JMenuItem about;
	JMenuItem howToPlay;
	JMenuItem again;
	TetrisFrame(){
		this.setExtendedState(JFrame.MAXIMIZED_BOTH);
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		int screenWidth = screenSize.width;
		int screenHeight = screenSize.height;
		panel = new TetrisPanel(screenWidth, screenHeight);
		panel.setFocusable(true);
		panel.addKeyListener(panel);
		panel.requestFocusInWindow();
		this.add(panel);
		menuBar = new JMenuBar();
		quit = new JMenu("Quit");
		help = new JMenu("Help");
		retry = new JMenu("Retry");
		exit = new JMenuItem("Exit");
		about = new JMenuItem("About");
		howToPlay = new JMenuItem("How To Play");
		again = new JMenuItem("Again");
		exit.addActionListener(this);
		quit.add(exit);
		menuBar.add(quit);
		about.addActionListener(this);
		help.add(about);
		howToPlay.addActionListener(this);
		help.add(howToPlay);
		menuBar.add(help);
		again.addActionListener(this);
		retry.add(again);
		menuBar.add(retry);
		this.setJMenuBar(menuBar);
		this.setTitle("TETRIS");
		this.setResizable(false);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setVisible(true);
	}
	@Override
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub
		if (e.getSource() == exit) {
			System.exit(0);
		}else if (e.getSource() == about) {
			JOptionPane.showMessageDialog(null, "TETRIS game by Ömer ATİLLA", "Information Message", JOptionPane.INFORMATION_MESSAGE);
		}else if (e.getSource() == howToPlay) {
			JTextArea txtArea = new JTextArea();
			txtArea.setText("Tetris Game Rules\r\n"
					+ "1. Objective\r\n"
					+ "The player's goal is to place different-shaped blocks (Tetrominoes) that fall from the top of the screen to form complete horizontal lines.\r\n"
					+ "\r\n"
					+ "Completed horizontal lines are cleared from the screen, and the player earns points.\r\n"
					+ "\r\n"
					+ "The objective is to score the highest possible points by continuing to place blocks for as long as possible.\r\n"
					+ "\r\n"
					+ "2. Game Area (Grid)\r\n"
					+ "The game is played on a vertical grid of a specific width and height. (Typically 10 cells wide and 20 cells high.)\r\n"
					+ "\r\n"
					+ "3. Block Movement\r\n"
					+ "Blocks begin to fall from the top row when the game starts.\r\n"
					+ "\r\n"
					+ "The player controls the falling block using keyboard keys:\r\n"
					+ "\r\n"
					+ "Right/Left Arrow Keys: Move the block right or left.\r\n"
					+ "\r\n"
					+ "Up Arrow Key or Spacebar: Rotate the block around its center.\r\n"
					+ "\r\n"
					+ "Down Arrow Key: Temporarily increases the block's falling speed.\r\n"
					+ "\r\n"
					+ "When a block lands on top of another block or reaches the bottom of the game area, it stops and becomes fixed in its position.\r\n"
					+ "\r\n"
					+ "4. Scoring\r\n"
					+ "Placing each block and clearing lines earns the player points.\r\n"
					+ "\r\n"
					+ "Clearing more than one line at the same time rewards more points. (e.g., one line might be 100 points, two lines 300, three lines 500, four lines 800.)\r\n"
					+ "\r\n"
					+ "After a line is cleared, the blocks above it fall down, and a new empty space is created.\r\n"
					+ "\r\n"
					+ "5. Game Over\r\n"
					+ "The game ends when a new block is created and there is no room for it to appear on the screen, causing it to overlap the game area's top boundary.\r\n"
					+ "\r\n"
					+ "When the game ends, the player's total score is displayed.");
			txtArea.setEditable(false);
			JFrame howToPlayFrame = new JFrame("How to play");
			howToPlayFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			howToPlayFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
			howToPlayFrame.add(txtArea);
			howToPlayFrame.setVisible(true);
		}
		else if (e.getSource() == again) {
			panel.resetGame();
		}
	}
}

package general;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main extends Canvas implements Runnable {

	private static final long serialVersionUID = 1L;
	
	private int entityCount = 16;
	private List<Star> star = new ArrayList<>();
	
	private Thread thread;
	private boolean isRunning = false;
	
	public Main() {
		new Window(this, 800, 600);
		//Sound.playSound("space.wav");;
		Random rand = new Random();
		for(int i = 0; i < entityCount; i++) {
			for(int j = 0; j < entityCount; j++) { 
				star.add(new Star((200*i+1)-400, (150*j+1)-300, rand));
			}
		}
		start();
	}
	private synchronized void start() {
		if (isRunning) return;
		
		thread = new Thread(this);
		thread.start();
		isRunning = true;
	}
	private synchronized void stop() {
		if (!(isRunning)) return;
		
		try {
			thread.join();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		isRunning = false;
	}
	public void run() {
		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 / amountOfTicks;
		double delta = 0;
		long timer = System.currentTimeMillis();
		int updates = 0;
		int frames = 0;
		while(isRunning) {
			long now = System.nanoTime();
			delta += (now - lastTime) / ns;
			lastTime = now;
			while(delta >= 1) {
				tick();
				updates++;
				delta--;
			}
			render();
			frames++;
					
			if(System.currentTimeMillis() - timer > 1000) {
				timer += 1000;
				System.out.println("FPS: " + frames + " TICKS: " + updates);
				frames = 0;
				updates = 0;
			}
		}
		stop();
	}
	public void tick() {
		star.stream().forEach(s -> s.tick());
	}
	public void render() {
		BufferStrategy bs = this.getBufferStrategy();
		if (bs == null) {
			this.createBufferStrategy(3);
			return;
		}
		
		Graphics g = bs.getDrawGraphics();
		g.setColor(Color.BLACK);
		g.fillRect(0, 0, 800, 600);
		star.stream().forEach(s -> s.render(g));
		
		g.dispose();
		bs.show();
	}
	public static void main(String[] args) {
		new Main();
	}
	class Star {
		double x, y, size, superX, superY, xCounter, yCounter;
		private Random rand;
		private Color col;
		public Star(double tempx, double tempy, Random temprand) {
			x = tempx;
			y = tempy;
			rand = temprand;
			col = new Color(rand.nextInt(255),rand.nextInt(255),255);
		}
		public void tick() {
			x = (x*1.05);
			xCounter = xCounter+0.05;
			superX = Math.sin(xCounter)*100;
			y = (y*1.04);
			yCounter = yCounter+0.05;
			superY = Math.cos(yCounter)*100;
			if (y > 300 || x > 400 || y < -300 || x < -400) {
				x = rand.nextInt(100)-50;
				y = rand.nextInt(100)-50;
			}
		}
		public void render(Graphics g) {
			g.setColor(col);
			if(Math.abs(x)>Math.abs(y)) size = x;
			else size = y;
			g.fillRect((int)(x+400+superX), (int)(y+300+superY), Math.abs((int)(size/50)) + 1, Math.abs((int)(size/50)) + 1);
			//if((superX + x*x + y*y + superY) > 5000) 
		}
	}
}
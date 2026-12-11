package games_horse;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JProgressBar;

import main.Main;

public class Horse implements Comparable<Horse>{
	private static final Color CHESTNUT = new Color(130, 110, 75);
	private static final Color WHITE = new Color(10, 10, 10);
	private static final Color DARK = new Color(25, 22, 20);
	private static final Color GRAY = new Color(175, 175, 175);
	private static final Color GINGER = new Color(170, 125, 45);
	private static final Color CREAM = new Color(215, 185, 140);
	
	private static final Color[] BASE_COLORS = {CHESTNUT, WHITE, DARK, GRAY, GINGER, CREAM};
	private static final Color[] MANE_COLORS = {WHITE, DARK, CHESTNUT, GRAY};
	private static final String[] NAMES1 = {"", "Sea", "Sunday", "American", "War", "Deep", "Gold", "Vaguely", "Forever", "Admire", "Chestnut", "Darley", "Godolphin", "Byerly","Native", "Black", "Red", "Flying", "Loud", "Jolly","Silly","River", "Speed", "Card", "Slow" , "Silver", "Ghost", "Imperial"};
	private static final String[] NAMES2 = {"Biscuit", "Silence", "Pharaoh", "Admiral", "Secretariat", "Eclipse", "Assault", "Impact", "Arabian", "Turk", "Sultan", "Young", "Opera", "Tempo", "Soverignty", "City", "Dancer", "Ship", "Diamond", "Cross", "Ace", "King", "Valkyrie", "Bullet", "Rider"};
	public static final double STAMINA_CONSERVATION_CONSTATNT = 0.4;
	public static final double STAMINA_DRAIN_CONSTANT = 5;
	
	private Random horseSeed;
	
	private Color color1, color2;
	private String name;
	private ImageIcon image;
	private BufferedImage iBase, iMane, iMaskMain, iMaskSec;
	private JProgressBar raceProgressBar;
	
	public double speed = 1500, accel = 30, stam = 750, potential;
	public double consistency;
	public int winningStreak = 0;
	
	public double distanceRun = 0;
	public double performance;
	
	public double targetSpeed, currentSpeed;
	public double realAcc, realSpd;
	
	public boolean finished, isEarly = false, isLate = false;
	
	public double hp;
	public boolean isTired, isSpurt;
	public double horseStm;
	
	public Style style;
	
	public enum Style{
		FRONTRUNNER(0, 0.05, 1, 1),
		PACER(0.1, 0.175, 0.75, 1.75),
		CLOSER(0.175, 0.225, 0.5, 2.25);
		
		public double closestToLead, furthestFromLead, paceDownMult, spurtMult;
		
		Style(double lowerBound, double higherBound, double pacedown, double spurt){
		
			this.closestToLead = lowerBound;
			this.furthestFromLead = higherBound;
			this.paceDownMult = pacedown;
			this.spurtMult = spurt;
		}
		
		
	}
	public Horse() {
		horseSeed = new Random();
		image = drawImage();
		
		
		
		
		if(!Main.debugPerfectHorses()) {
			speed += horseSeed.nextInt(0, 500);
			
			accel += horseSeed.nextInt(0, 20);
			
			stam += horseSeed.nextInt(0, 1250);
			
			potential = speed + accel*40 + stam;
			
			
			
			consistency = horseSeed.nextInt(75, 100)/100;
		}
		else {
			speed = 2000;
			
			accel = 50;
			
			stam = 2000;
			
			potential = speed + accel*40 + stam;
			
			
			
			consistency = 0.5;
		}
		
		
		style = Style.values()[horseSeed.nextInt(Style.values().length)];
		
		
		name = NAMES1[horseSeed.nextInt(NAMES1.length)] + " " + NAMES2[horseSeed.nextInt(NAMES2.length)];
	}
	
	private ImageIcon drawImage() {
		iBase = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
		iMane = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
		File fBase = new File("res/horse_base.png");
		File fMane = new File("res/horse_mane.png");
		File fMask1 = new File("res/horse_mask_main.png");
		File fMask2 = new File("res/horse_mask_sec.png");
		
		try {
			iBase = ImageIO.read(fBase);
			iMane = ImageIO.read(fMane);
			iMaskMain = ImageIO.read(fMask1);
			iMaskSec = ImageIO.read(fMask2);
		} catch (IOException e1) {
			e1.printStackTrace();
		}
		

		Color bColor = BASE_COLORS[horseSeed.nextInt(BASE_COLORS.length)];
		Color mColor = MANE_COLORS[horseSeed.nextInt(MANE_COLORS.length)];
		
		color1 = new Color(horseSeed.nextInt(256), horseSeed.nextInt(256), horseSeed.nextInt(256));
		color2 = new Color(horseSeed.nextInt(256), horseSeed.nextInt(256), horseSeed.nextInt(256));
		
		colorHorse(bColor, iBase);
		colorHorse(mColor, iMane);
		colorHorse(color1, iMaskMain);
		colorHorse(color2, iMaskSec);
		
		overlay(iBase, iMane);
		overlay(iBase, iMaskMain);
		overlay(iBase, iMaskSec);
		
		raceProgressBar = new JProgressBar(0, 10000000);
		raceProgressBar.setForeground(color1);
		raceProgressBar.setBackground(color1.darker());
		
		raceProgressBar.setOpaque(false);
		raceProgressBar.setValue(0);
		
		ImageIcon ic = new ImageIcon(iBase);
		return ic;
	}
	
	
	public double setHorseStam(double v) {
		return v > realSpd ? Math.pow(realSpd, 2)/ (2000*2000) : Math.pow(v, 2)/ (2000*2000) ;
	}
	
	public double calculateHP(Race r, double d, double v) {

		double k = setHorseStam(v)*r.raceStm*STAMINA_DRAIN_CONSTANT;
		
		return k*d/v;
	}
	
	public double calculatePace(Race r) {
		if (isSpurt) {
			return this.realSpd*style.spurtMult;
		}
		
		double hpNeeded = calculateHP(r, (r.getDistance() - this.distanceRun), this.currentSpeed);
		
		if (this.isLate) {
			double hpNeededSpurt = calculateHP(r, (r.getDistance() - this.distanceRun), this.realSpd*this.style.spurtMult);
		
			if (this.hp - hpNeededSpurt >= 0) {
				this.isSpurt = true;
				return this.realSpd*style.spurtMult;
			}
			else {
				return this.hp - hpNeeded >= this.stam*STAMINA_CONSERVATION_CONSTATNT ? this.realSpd : 0;
			}
		}
		else {
			
			return this.hp - hpNeeded >= this.stam*STAMINA_CONSERVATION_CONSTATNT ? this.realSpd : 0;
		}	
		
		
	}
	
	public void calculateTargetSpeed(Race r) {
		
		ArrayList<Horse> horses = r.getHorses();
		
		if (this.isLate || this.isEarly) {
			this.targetSpeed = calculatePace(r);
		}
		else {
			double dist = horses.getFirst().distanceRun - this.distanceRun;
			double closest = this.style.closestToLead*r.getDistance() ;
			double furthest = this.style.furthestFromLead*r.getDistance() ;
			if (dist  >= closest && dist <= furthest) {
				this.targetSpeed = calculatePace(r);
			}
			else{
				if (dist < closest ) {
					this.targetSpeed = horses.getFirst().currentSpeed*style.paceDownMult ;
				}
				else {
					this.targetSpeed = this.realSpd;
				}
			}
			
			if (this.targetSpeed > this.realSpd) {
				this.targetSpeed = this.realSpd;
			}
		}
		
		if (this.isTired) {
			this.targetSpeed /= 2;
		}
		
		
	}
	
	private void colorHorse(Color c, BufferedImage i) {
		for(int y = 0; y < i.getHeight(); y++) {
		    for(int x = 0; x < i.getWidth(); x++)
		    {
		    	int colorNum  = i.getRGB(x, y);
		    	if ( colorNum != 0) {
		    		Color imageColor = multiplyColor(new Color(colorNum), c);
		    		i.setRGB(x, y, imageColor.getRGB());
		    	}
		        
		        
		    }
		}
	}
	
	private void overlay(BufferedImage i1, BufferedImage i2) {
		for(int y = 0; y < i2.getHeight(); y++) {
		    for(int x = 0; x < i2.getWidth(); x++)
		    {
		    	int colorNum  = i2.getRGB(x, y);
		    	if ( colorNum != 0) {
		    		Color imageColor = new Color(colorNum);
		    		i1.setRGB(x, y, imageColor.getRGB());
		    	}
		  
		        
		    }
		}
	}
	
	private Color multiplyColor(Color color1, Color color2) {
		float[] color1Components = color1.getRGBComponents(null);   
	    float[] color2Components = color2.getRGBColorComponents(null);
	    float[] newComponents = new float[3]; 

	    for(int i = 0; i < 3; i++)
	        newComponents[i] = color1Components[i] * color2Components[i];

	    return new Color(newComponents[0], newComponents[1], newComponents[2],
	        color1Components[3]);
	}
	
	public ImageIcon getImage() {
		return this.image;
	}
	
	public JProgressBar getProgress() {
		return this.raceProgressBar;
	}
	public void setProgress(JProgressBar p) {
		this.raceProgressBar = p;
	}
	public String getName() {
		return this.name;
	}
	public void setName(String s) {
		this.name = s;
	}
	public Color[] getColors() {
		
		return new Color[] {color1, color2};
	}
	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return name + "| " + distanceRun/Race.SPEED_TO_DISTANCE_RATIO +"m | " + hp + "/" + stam + "hp | speed:" + currentSpeed + " |"  ;
	}

	@Override
	public int compareTo(Horse o) {
		
		return this.distanceRun <= o.distanceRun ? 1 : -1;
	}
	
	public boolean equalsHorse(Horse obj) {
		
		return this.name ==  obj.name;
	}
}

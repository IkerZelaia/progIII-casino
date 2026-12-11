package games_poker;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

import javax.swing.SwingUtilities;

import card.Card;
import card.Deck;

public class Dealer extends Thread {
	
	private final Deck deck;
	private final List<PokerPlayerPanel> players;
	private final int cardsPerPlayer;
	private final int delayMs;
	
	public Dealer (Deck deck, List<PokerPlayerPanel> players, int cardsPerPlayer, int delayMs) {
		super("Dealer");
		this.deck = deck;
		this.players = players;
		this.cardsPerPlayer = cardsPerPlayer;
		this.delayMs = delayMs;
		setDaemon(true);
		
	}
	
	@Override
	public void run() {
		// TODO Auto-generated method stub
		try {
			deck.shuffle();
			for (int round = 0; round < cardsPerPlayer; round++) {
				for (PokerPlayerPanel player : players) {
					Card card = deck.draw();
					player.receiveCard(card);
					SwingUtilities.invokeLater(() -> player.showCard(card));
					Thread.sleep(delayMs);
					
				}
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} 
	}
	
}

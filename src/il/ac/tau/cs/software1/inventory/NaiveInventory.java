package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	// TODO: add the fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored
	private Collectible[] collectibles;
	private int collectibleCounter;

	public NaiveInventory() {
		this.collectibles = new Collectible[INITIAL_CAPACITY];
		this.collectibleCounter = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (collectibleCounter == collectibles.length){
			Collectible[] doubledArray = new Collectible[2*collectibleCounter];
			for(int i = 0; i<collectibleCounter;i++){
				doubledArray[i] = collectibles[i];
			}
			collectibles = doubledArray;
		}
			collectibles[collectibleCounter] = collectible;
			collectibleCounter ++;
	}

	@Override
	public float getTotalWeight() {
		float weight = 0;
		for (int i = 0; i < collectibleCounter; i++){
			weight = weight + collectibles[i].getWeight();
		}
		return weight;
	}

	@Override
	public int getCurrentCount() {
		return collectibleCounter;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return collectibles;
	}
}

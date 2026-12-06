package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] arr;
	private int counter;
	// TODO: add the fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored

	public NaiveInventory() {
		this.arr = new Collectible[INITIAL_CAPACITY];
		counter = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if(counter == arr.length)
		{
			Collectible[] prevarr = arr;
			arr = new Collectible[arr.length * 2];
			for(int i = 0; i < prevarr.length; i++)
			{
				arr[i] = prevarr[i];
			}
		}
		arr[counter] = collectible;
		counter++;
	}

	@Override
	public float getTotalWeight() {
		float sum = 0;
		for(int i = 0; i < counter; i++)
		{
			sum += arr[i].getWeight();
		}
		return sum;
	}

	@Override
	public int getCurrentCount() {
		return counter;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return arr;
	}
}

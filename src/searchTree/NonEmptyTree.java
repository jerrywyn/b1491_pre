package searchTree;

import java.util.Collection;

/**
 * This class represents a non-empty search tree. An instance of this class
 * should contain:
 * <ul>
 * <li>A key
 * <li>A value (that the key maps to)
 * <li>A reference to a left Tree that contains key:value pairs such that the
 * keys in the left Tree are less than the key stored in this tree node.
 * <li>A reference to a right Tree that contains key:value pairs such that the
 * keys in the right Tree are greater than the key stored in this tree node.
 * </ul>
 *  
 */
 public class NonEmptyTree<K extends Comparable<K>, V> implements Tree<K, V> {
	
	private Tree<K,V> left, right; // represents the left and right subtrees
	private K key; // used to access value
	private V value; // value that key maps onto

	/** Initializes a nonempty tree
	 * 
	 * @param key of type K
	 * @param value of type V
	 * @param left subtree
	 * @param right subtree
	 */
	public NonEmptyTree(K key, V value, Tree<K,V> left, Tree<K,V> right) { 
		this.key = key;
		this.value = value;
		this.left = left;
		this.right = right;
	}

	/** Looks for a specified key in the tree. If it is found, it returns the value.
	 * If not, it returns null
	 * 
	 * @param key to search for in tree
	 * @return value mapped to key if it exists
	 */
	public V search(K key) {
		int comparison = this.key.compareTo(key);
		
		if(comparison == 0) {
			// value is found
			return value;
		} else if(comparison > 0) {
			// if key is smaller than key in current tree, search in left subtree
			return left.search(key);
		} else {
			// if key is bigger than key in current tree, search in right subtree
			return right.search(key);
		}
	}
	
	/** Inserts a key with its value into the tree. If key is already in tree,
	 * value is replaced
	 * 
	 * @param key to insert
	 * @param value that key maps to
	 * @return updated tree
	 */
	public NonEmptyTree<K, V> insert(K key, V value) {
		int comparison = this.key.compareTo(key);
		
		if(comparison == 0) {
			// if key is already in tree, replace old value with a new one
			this.value = value;
		} else if(comparison > 0) {
			// if key is smaller than key in current tree, search in left subtree
			left = left.insert(key, value);
		} else {
			// if key is bigger than key in current tree, search in right subtree
			right = right.insert(key, value);
		}
		
		return this;
	}
	
	/** Removes the specified key from the tree
	 * 
	 * @param key to delete
	 * @return updated tree
	 */
	public Tree<K, V> delete(K key) {
		int comparison = this.key.compareTo(key);
		
		if(comparison == 0) {
			// This is the key to delete
			 
			try {
				/* Try getting the max value of the left subtree. If it does not exist,
				 * just return the right value, which is either empty or nonempty
				 */
				K leftMax = left.max();
				
				/* if max left value does exist, create a new tree with the max value as the root,
				 * the left tree being a tree without the max value, and the right tree intact
				 */
				return new NonEmptyTree<K, V>(leftMax, left.search(leftMax), left.delete(leftMax), right);
			} catch (TreeIsEmptyException E) {
				// Nothing to do
			}
			
			return right;
		} else if(comparison > 0) {
			// if key is smaller than key in current tree, search in left subtree
			left = left.delete(key);
		} else {
			// if key is bigger than key in current tree, search in right subtree
			right = right.delete(key);
		}
		
		return this;
	}

	/** Returns the largest key value in the tree
	 * 
	 * @return max value if it exists
	 */
	public K max() {
		// keep on going down the right side of the list until an exception is thrown
		try {
			return right.max();
		} catch(TreeIsEmptyException E) {
			return key;
		}
	}

	/** Returns the smallest key value in the tree
	 * 
	 * @return min value if it exists
	 */
	public K min() {
		// keep on going down the left side of the list until an exception is thrown
		try {
			return left.min();
		} catch(TreeIsEmptyException E) {
			return key;
		}
	}

	/** Returns the size of the tree
	 * 
	 * @return size of tree
	 */
	public int size() {
		// return 1 (this node) + number of nodes on left and right branches
		return 1 + left.size() + right.size();
	}

	/** Adds all the keys in order to a given collection
	 * 
	 * @param collection which keys are added to
	 */
	public void addKeysToCollection(Collection<K> c) {
		/* to add keys in sorted order, traverse the tree in order by recursively
		 * calling left tree, adding current value to collection, and then 
		 * recursively calling right tree
		 */
		left.addKeysToCollection(c);
		c.add(key);
		right.addKeysToCollection(c);
	}
	
	/** Returns a tree containing all of the values between the given range
	 * 
	 * @param lower bound key
	 * @param upper bound key
	 * @return tree containing values within the bound
	 */
	public Tree<K,V> subTree(K fromKey, K toKey) {
		int lowComp = this.key.compareTo(fromKey);
		int highComp = this.key.compareTo(toKey);
		
		if(highComp > 0) {
			/* current node is too large, so try to move in bounds by calling
			 * the left subtree
			 */
			return left.subTree(fromKey, toKey);
		} else if (lowComp < 0) {
			/* current node is too small, so try to move in bounds by calling
			 * the right subtree
			 */
			return right.subTree(fromKey, toKey);
		} else {
			/* return a new tree that is within the given bounds
			 */
			return new NonEmptyTree<K, V>(key, value, left.subTree(fromKey, toKey), right.subTree(fromKey, toKey));
		}
	}
	
	/** Provides a string representation of the tree in sorted order
	 * 
	 * @return string representation of tree
	 */
	public String toString() {
		return left + " " + key + ", " + value + " " + right;
	}

	@Override
	public K getKey() {
		return key;
	}

	@Override
	public V getValue() {
		return value;
	}

	@Override
	public Tree<K, V> getLeft() {
		return left;
	}

	@Override
	public Tree<K, V> getRight() {
		return right;
	}
}
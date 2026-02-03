package searchTree;

import java.util.Collection;

/**
 * This class is used to represent the empty search tree: a search tree that
 * contains no entries.
 * 
 * This class is a singleton class: since all empty search trees are the same,
 * there is no need for multiple instances of this class. Instead, a single
 * instance of the class is created and made available through the static field
 * SINGLETON.
 * 
 * The constructor is private, preventing other code from mistakenly creating
 * additional instances of the class.
 *  
 */
 public class EmptyTree<K extends Comparable<K>,V> implements Tree<K,V> {
	/**
	 * This static field references the one and only instance of this class.
	 * We won't declare generic types for this one, so the same singleton
	 * can be used for any kind of EmptyTree.
	 */
	private static EmptyTree SINGLETON = new EmptyTree();

	// returns the only instance of this empty tree
	public static  <K extends Comparable<K>, V> EmptyTree<K,V> getInstance() {
		return SINGLETON;
	}

	/**
	 * Constructor is private to enforce it being a singleton
	 *  
	 */
	private EmptyTree() {
		// Nothing to do
	}
	
	/** Nothing to search for, so return null
	 */
	public V search(K key) {
		return null;
	}
	
	/** Adds a new node to the empty tree
	 * 
	 * @param key to add
	 * @param value that maps to new key
	 * @return a new nonempty tree with both children pointing to an instance of
	 * this empty tree
	 */
	public NonEmptyTree<K, V> insert(K key, V value) {
		return new NonEmptyTree<K, V>(key, value, this, this);
	}

	/** Nothing to delete, so just return this
	 */
	public Tree<K, V> delete(K key) {
		return this;
	}
	
	/** Cannot call max on empty tree
	 */
	public K max() throws TreeIsEmptyException {
		throw new TreeIsEmptyException();
	}

	/** Cannot call min on empty tree
	 */
	public K min() throws TreeIsEmptyException {
		throw new TreeIsEmptyException();
	}

	/** No elements, so just return 0
	 */
	public int size() {
		return 0;
	}

	/** No keys to add to collection
	 */
	public void addKeysToCollection(Collection<K> c) {
		// Nothing to do
	}

	/** No elements to create subtree
	 */
	public Tree<K,V> subTree(K fromKey, K toKey) {
		return this;
	}
	
	/** String representation is just an empty string
	 */
	public String toString() {
		return "";
	}

	@Override
	public K getKey() {
		return null;
	}

	@Override
	public V getValue() {
		return null;
	}

	@Override
	public Tree<K, V> getLeft() {
		return null;
	}

	@Override
	public Tree<K, V> getRight() {
		return null;
	}
}
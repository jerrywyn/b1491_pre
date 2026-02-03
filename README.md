# Word Frequency Tree Parser

## About
This app is based on an old school project where we had to implement a .txt parser that maps each word in the document to the amount of times that it appears. It uses a tree data structure to store all of the words, and it relies on some unconventional methods to add/delete to the tree. Specifically, it relies a lot of exceptions, with the different functions being called based on what exceptions are thrown. The GUI allows the user to:
- View all words as a scrollable list
- View the top 10 most used words as a bar graph
- View the binary search tree storing the data (Tree View), with an option to limit how many layers are rendered and scroll to see the entire tree; each node shows the word and its frequency. No external libraries are used for the BST visualization (JavaFX Canvas only).

## Dependencies
This project is a JavaFX project to help with displaying bar graphs. I used JavaFX 21 for Eclipse (Non-Modular From IDE)

## Setup
1. Import the project into Eclipse.
2. Make sure JavaFX 21 is correctly configured:
    - I used this tutorial: https://www.youtube.com/watch?v=_7OM-cMYWbQ
    - Add JavaFX and the JavaFX SDK to your build path (I put mine under modulepath)
    - Add VM arguments:
     ```
     --module-path /path/to/javafx-sdk-21/lib --add-modules javafx.controls,javafx.fxml
     ```
    - You might have to uncheck the -XstartOnFirstThread option
3. Run `WordCountGUIRevamp` to test functionality. 


## Structure
- bin
- src
    - application
        - WordCountGUIRevamp.java
    - searchTree
        - EmptyTree.java
        - NonEmptyTree.java
        - SearchTreeMap.java
        - Tree.java
        - TreeIsEmptyException.java

## Tree visualization helpers
The `Tree` interface includes optional accessors for visualization: `getKey()`, `getValue()`, `getLeft()`, and `getRight()`. These return `null` for empty trees and allow traversing the BST without using the exception-based `min()`/`max()` pattern. `SearchTreeMap` exposes `getRoot()` so the GUI can render the tree.

## Folders and other Notes
- searchTree contains the functionality for the main program. 
- Some sample .txt files have been provided

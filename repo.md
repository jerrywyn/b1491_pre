# Repo: Word Frequency Tree Parser (b1491_pre)

## Repo 简介

JavaFX 应用：从 .txt 文件解析单词，用自定义二叉搜索树 (BST) 存储每个单词及其出现次数。支持三种视图：全部单词列表（可滚动）、前 10 高频词柱状图、以及 BST 树形可视化（可设置渲染层数、可滚动，节点显示单词与频次）。

## Prompt

I'm making an app using JavaFX. The app takes a .txt file as input, and parses all words contained, saving all words with how many times they appeared in a custom tree map data structure. Currently the user can either display all words along with how many times they appear in the file; this is displayed as a scrollable list. Or the user can view the top ten frequently used words, displayed as a bar graph. I want another option to be added, allowing the user to view the binary search tree storing the data.

Take into account the following:
- The tree can be very large, so add an option for the total number of layers of the tree to be rendered.
- Ensure the user can view the entire tree, allowing the user to scroll is probably the best way to achieve this.
- When displaying a node in the tree, the rendered node should display the word with its frequency.
- You may want to include some functions for handling the tree data structure. Currently, there are no functions returning the left or right tree. Adding this may be helpful for visualization.
- The main implementation of the tree functions leans on some not-so-conventional methods, some methods traverse the tree until it throws an error, executing code following from that error's details. Make sure to stay aware of this, but do not rewrite any of the previous code.
- Try not to use any external libraries when showing the BST. If you do make use of any external libraries, elaborate on which ones are used, and give details on how to install them.

package application;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
import searchTree.SearchTreeMap;
import searchTree.Tree;
import javafx.collections.FXCollections;

public class WordCountGUIRevamp extends Application {
    // Remove the static country strings as they're no longer needed
    // final static String austria = "Austria";
    // ... existing code ...

    private static final int TREE_NODE_WIDTH = 90;
    private static final int TREE_NODE_HEIGHT = 44;
    private static final int TREE_H_GAP = 24;
    private static final int TREE_V_GAP = 56;
    private static final int TREE_DEFAULT_MAX_LAYERS = 6;

    private TextField fileTextField;
    private TextArea listViewArea;
    private BarChart<String, Number> barChart;
    private SearchTreeMap<String, Integer> wordMap;
    private Label statusLabel;
    private ScrollPane treeScrollPane;
    private Canvas treeCanvas;
    private Spinner<Integer> maxLayersSpinner;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Word Count Analyzer");

        // Input section
        HBox inputBox = new HBox(10);
        inputBox.setAlignment(Pos.CENTER_LEFT);
        Label fileLabel = new Label("File:");
        fileTextField = new TextField("shakespeare.txt");
        Button countButton = new Button("Count Words");
        countButton.setOnAction(e -> processFile());
        inputBox.getChildren().addAll(fileLabel, fileTextField, countButton);

        // View toggle
        ToggleGroup viewToggle = new ToggleGroup();
        RadioButton listViewButton = new RadioButton("List View");
        listViewButton.setToggleGroup(viewToggle);
        listViewButton.setSelected(true);
        RadioButton chartViewButton = new RadioButton("Chart View");
        chartViewButton.setToggleGroup(viewToggle);
        RadioButton treeViewButton = new RadioButton("Tree View");
        treeViewButton.setToggleGroup(viewToggle);
        // Max layers for tree view (only visible when Tree View selected)
        maxLayersSpinner = new Spinner<>(1, 20, TREE_DEFAULT_MAX_LAYERS);
        maxLayersSpinner.setEditable(true);
        maxLayersSpinner.setPrefWidth(60);
        Label layersLabel = new Label("Max layers:");
        HBox treeOptions = new HBox(8, layersLabel, maxLayersSpinner);
        treeOptions.setAlignment(Pos.CENTER_LEFT);
        treeOptions.visibleProperty().bind(treeViewButton.selectedProperty());
        treeOptions.managedProperty().bind(treeViewButton.selectedProperty());
        HBox toggleBox = new HBox(20, listViewButton, chartViewButton, treeViewButton, treeOptions);
        toggleBox.setAlignment(Pos.CENTER_LEFT);
        
        VBox topContainer = new VBox(10);
        topContainer.getChildren().addAll(inputBox, toggleBox);
        topContainer.setPadding(new javafx.geometry.Insets(10));

        // List view (TextArea for word list)
        listViewArea = new TextArea();
        listViewArea.setEditable(false);
        ScrollPane listScroll = new ScrollPane(listViewArea);
        listScroll.setFitToWidth(true);
        listScroll.setFitToHeight(true);

        // Chart view
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Top Word Frequencies");
        xAxis.setLabel("Words");
        yAxis.setLabel("Frequency");

        // Tree view: scrollable canvas
        treeCanvas = new Canvas(800, 600);
        treeScrollPane = new ScrollPane(treeCanvas);
        treeScrollPane.setFitToWidth(true);
        treeScrollPane.setFitToHeight(true);
        treeScrollPane.setVisible(false);

        // StackPane to switch between views
        StackPane contentPane = new StackPane();
        contentPane.getChildren().addAll(listScroll, barChart, treeScrollPane);
        // Initially show list view
        barChart.setVisible(false);

        // Toggle view based on radio button selection
        viewToggle.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            listScroll.setVisible(newToggle == listViewButton);
            barChart.setVisible(newToggle == chartViewButton);
            treeScrollPane.setVisible(newToggle == treeViewButton);
            if (newToggle == treeViewButton) {
                updateTreeView();
            }
        });
        maxLayersSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (treeViewButton.isSelected()) {
                updateTreeView();
            }
        });

        // Status label for feedback
        statusLabel = new Label("Enter a file path and click 'Count Words'");

        // Main layout
        BorderPane root = new BorderPane();
        root.setTop(topContainer);
        root.setCenter(contentPane);
        root.setBottom(statusLabel);
        BorderPane.setAlignment(statusLabel, Pos.CENTER);
        BorderPane.setMargin(statusLabel, new javafx.geometry.Insets(10));

        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    // Process the file and update displays
    private void processFile() {
        String fileName = fileTextField.getText().trim();
        if (fileName.isEmpty()) {
            showAlert("Please enter a file path.");
            return;
        }

        wordMap = new SearchTreeMap<>();
        try {
            Path path = Paths.get(fileName);
            Scanner sc = new Scanner(path);
            Pattern p = Pattern.compile("[a-zA-Z]+");
            String word;
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                Scanner lineScanner = new Scanner(line);
                while ((word = lineScanner.findInLine(p)) != null) {
                    word = word.toLowerCase();
                    Integer count = wordMap.get(word);
                    wordMap.put(word, count == null ? 1 : count + 1);
                }
            }
            sc.close();

            // Update displays
            updateListView();
            updateChart();
            updateTreeView();
            statusLabel.setText("Processed " + fileName + " - " + wordMap.size() + " unique words");
        } catch (Exception e) {
            showAlert("Error processing file: " + e.getMessage());
            statusLabel.setText("Error: File not found or invalid");
        }
    }

    // Update the list view with all words and frequencies
    private void updateListView() {
        if (wordMap == null || wordMap.size() == 0) {
            listViewArea.setText("No words to display");
            return;
        }

        StringBuilder content = new StringBuilder();
        content.append(fileTextField.getText()).append("\n");
        content.append("Words Counted = ").append(wordMap.size()).append("\n");
        content.append("<Word #>\n");

        // Get keys in alphabetical order
        List<String> keys = wordMap.keyList();
        for (String key : keys) {
            content.append(key).append(" ").append(wordMap.get(key)).append("\n");
        }
        listViewArea.setText(content.toString());
    }

    // Update the bar chart with top 10 words by frequency
    private void updateChart() {
        if (wordMap == null || wordMap.size() == 0) {
            barChart.getData().clear();
            return;
        }

        // Get all entries and sort by frequency descending
        List<Map.Entry<String, Integer>> entries = new ArrayList<>();
        for (String key : wordMap.keyList()) {
            entries.add(new AbstractMap.SimpleEntry<>(key, wordMap.get(key)));
        }
        entries.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        // Take top 10 or fewer
        int displayCount = Math.min(10, entries.size());
        List<Map.Entry<String, Integer>> topEntries = entries.subList(0, displayCount);

        // Clear previous data
        barChart.getData().clear();
        
        List<String> categories = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : topEntries) {
            categories.add(entry.getKey());
        }
        ((CategoryAxis) barChart.getXAxis()).setCategories(FXCollections.observableArrayList(categories));


        // Create series for top words
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Word Frequencies");
        for (Map.Entry<String, Integer> entry : topEntries) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        barChart.getData().add(series);
    }

    // Helper method to show alert dialogs
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Data for one node to draw: position, parent position (for edge), and label (word + frequency).
     */
    private static class TreeNodeDraw {
        final double x, y, parentX, parentY;
        final String label;
        final boolean hasParent;

        TreeNodeDraw(double x, double y, double parentX, double parentY, String label, boolean hasParent) {
            this.x = x;
            this.y = y;
            this.parentX = parentX;
            this.parentY = parentY;
            this.label = label;
            this.hasParent = hasParent;
        }
    }

    /** One entry from inorder traversal: node, depth, and parent (for drawing edges). */
    private static class TreeEntry {
        final Tree<String, Integer> node;
        final int depth;
        final Tree<String, Integer> parent;

        TreeEntry(Tree<String, Integer> node, int depth, Tree<String, Integer> parent) {
            this.node = node;
            this.depth = depth;
            this.parent = parent;
        }
    }

    /**
     * Inorder traversal with depth limit; uses getLeft/getRight/getKey/getValue (no exceptions).
     * Fills list with (node, depth, parent) for each node up to maxLayers. Second pass converts
     * to (x, y, parentX, parentY, label) using inorder index for x and depth for y.
     */
    private static void collectTreeNodesInorder(Tree<String, Integer> node, int depth, int maxLayers,
                                                 Tree<String, Integer> parent, List<TreeEntry> out) {
        if (node == null || node.getKey() == null) return;
        if (depth >= maxLayers) return;
        Tree<String, Integer> left = node.getLeft();
        Tree<String, Integer> right = node.getRight();
        if (left != null && left.getKey() != null) {
            collectTreeNodesInorder(left, depth + 1, maxLayers, node, out);
        }
        out.add(new TreeEntry(node, depth, parent));
        if (right != null && right.getKey() != null) {
            collectTreeNodesInorder(right, depth + 1, maxLayers, node, out);
        }
    }

    private static List<TreeNodeDraw> buildDrawList(List<TreeEntry> entries) {
        int colWidth = TREE_NODE_WIDTH + TREE_H_GAP;
        int rowHeight = TREE_NODE_HEIGHT + TREE_V_GAP;
        Map<Tree<String, Integer>, Integer> indexByNode = new HashMap<>();
        for (int i = 0; i < entries.size(); i++) {
            indexByNode.put(entries.get(i).node, i);
        }
        List<TreeNodeDraw> drawList = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            TreeEntry e = entries.get(i);
            double x = (i + 0.5) * colWidth;
            double y = e.depth * rowHeight + 0.5 * TREE_NODE_HEIGHT;
            String label = e.node.getKey() + " : " + e.node.getValue();
            double parentX = 0, parentY = 0;
            boolean hasParent = false;
            if (e.parent != null && indexByNode.containsKey(e.parent)) {
                int pi = indexByNode.get(e.parent);
                parentX = (pi + 0.5) * colWidth;
                parentY = entries.get(pi).depth * rowHeight + 0.5 * TREE_NODE_HEIGHT;
                hasParent = true;
            }
            drawList.add(new TreeNodeDraw(x, y, parentX, parentY, label, hasParent));
        }
        return drawList;
    }

    private void updateTreeView() {
        if (wordMap == null) {
            treeCanvas.getGraphicsContext2D().clearRect(0, 0, treeCanvas.getWidth(), treeCanvas.getHeight());
            return;
        }
        Tree<String, Integer> root = wordMap.getRoot();
        if (root == null || root.getKey() == null) {
            treeCanvas.getGraphicsContext2D().clearRect(0, 0, treeCanvas.getWidth(), treeCanvas.getHeight());
            return;
        }
        int maxLayers = TREE_DEFAULT_MAX_LAYERS;
        try {
            maxLayers = maxLayersSpinner.getValue();
        } catch (Exception e) {
            maxLayers = TREE_DEFAULT_MAX_LAYERS;
        }
        maxLayers = Math.max(1, Math.min(20, maxLayers));
        List<TreeEntry> entries = new ArrayList<>();
        collectTreeNodesInorder(root, 0, maxLayers, null, entries);
        List<TreeNodeDraw> nodes = buildDrawList(entries);
        if (nodes.isEmpty()) {
            treeCanvas.getGraphicsContext2D().clearRect(0, 0, treeCanvas.getWidth(), treeCanvas.getHeight());
            return;
        }
        int colWidth = TREE_NODE_WIDTH + TREE_H_GAP;
        int rowHeight = TREE_NODE_HEIGHT + TREE_V_GAP;
        double canvasW = Math.max(800, nodes.size() * colWidth + 40);
        double canvasH = Math.max(400, maxLayers * rowHeight + 40);
        treeCanvas.setWidth(canvasW);
        treeCanvas.setHeight(canvasH);
        GraphicsContext gc = treeCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvasW, canvasH);
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(1.5);
        for (TreeNodeDraw n : nodes) {
            if (n.hasParent) {
                gc.strokeLine(n.parentX, n.parentY, n.x, n.y);
            }
        }
        gc.setFill(Color.LIGHTBLUE);
        gc.setStroke(Color.DARKBLUE);
        gc.setLineWidth(1);
        gc.setFont(Font.font("System", 11));
        for (TreeNodeDraw n : nodes) {
            double rx = n.x - TREE_NODE_WIDTH / 2;
            double ry = n.y - TREE_NODE_HEIGHT / 2;
            gc.fillRoundRect(rx, ry, TREE_NODE_WIDTH, TREE_NODE_HEIGHT, 6, 6);
            gc.strokeRoundRect(rx, ry, TREE_NODE_WIDTH, TREE_NODE_HEIGHT, 6, 6);
            String text = n.label.length() > 14 ? n.label.substring(0, 12) + "…" : n.label;
            gc.setFill(Color.BLACK);
            gc.fillText(text, rx + 4, ry + TREE_NODE_HEIGHT / 2 + 4);
            gc.setFill(Color.LIGHTBLUE);
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
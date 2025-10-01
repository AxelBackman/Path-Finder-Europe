import javafx.application.Application;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.*;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PathFinder extends Application {
    private Button btnNewPlace;
    private Stage stage;
    private Pane outPutArea;
    private ListGraph<Location> listGraph;
    private Location from;
    private Location to;
    private boolean change;

    @Override
    public void start(Stage primaryStage) {
        listGraph = new ListGraph<>();
        stage = primaryStage;
        BorderPane root = new BorderPane();
        outPutArea = new Pane();
        outPutArea.setId("outputArea");

        root.setStyle("-fx-font-size:15.55");
        stage.setTitle("PathFinder");
        Menu menuFile = new Menu("File");
        menuFile.setId("menuFile");

        MenuItem menuNewMap = new MenuItem("New Map");
        menuNewMap.setId("menuNewMap");
        menuNewMap.setOnAction(new NewMapHandler());
        MenuItem menuOpenFile = new MenuItem("Open");
        menuOpenFile.setId("menuOpenFile");
        menuOpenFile.setOnAction(new OpenHandler());
        MenuItem menuSaveFile = new MenuItem("Save");
        menuSaveFile.setId("menuSaveFile");
        menuSaveFile.setOnAction(new SaveHandler());
        MenuItem menuSaveImage = new MenuItem("Save Image");
        menuSaveImage.setId("menuSaveImage");
        menuSaveImage.setOnAction(new SaveImageHandler());
        MenuItem menuExit = new MenuItem("Exit");
        menuExit.setId("menuExit");
        menuExit.setOnAction(new ExitHandler());

        menuFile.getItems().addAll(menuNewMap, menuOpenFile, menuSaveFile, menuSaveImage, menuExit);
        MenuBar menu = new MenuBar(menuFile);
        menu.setId("menu");
        root.setTop(menu);

        Button btnFindPath = new Button("Find Path");
        btnFindPath.setId("btnFindPath");
        btnFindPath.setOnAction(new FindPathHandler());
        Button btnShowConnection = new Button("Show Connection");
        btnShowConnection.setId("btnShowConnection");
        btnShowConnection.setOnAction(new ShowConnectionHandler());
        btnNewPlace = new Button("New Place");
        btnNewPlace.setId("btnNewPlace");
        btnNewPlace.setOnAction(new NewPlaceHandler());
        Button btnNewConnection = new Button("New Connection");
        btnNewConnection.setId("btnNewConnection");
        btnNewConnection.setOnAction(new NewConnectionHandler());
        Button btnChangeConnection = new Button("Change Connection");
        btnChangeConnection.setId("btnChangeConnection");
        btnChangeConnection.setOnAction(new ChangeConnectionHandler());
        FlowPane btnPane = new FlowPane();
        btnPane.getChildren().addAll(btnFindPath, btnShowConnection, btnNewPlace, btnNewConnection, btnChangeConnection);
        btnPane.setPadding(new Insets(2));
        btnPane.setHgap(2);
        root.setCenter(btnPane);
        root.setBottom(outPutArea);
        Scene scene = new Scene(root, 620, 80);
        stage.setScene(scene);
        stage.setOnCloseRequest(new WindowExitHandler());
        stage.show();
    }

    class NewMapHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            if (!alertUnsavedChanges()) {
                try {
                    clearBoard();
                    addImage("europa.gif");
                    change = true;
                } catch (IllegalArgumentException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Kan inte öppna filen!");
                    alert.showAndWait();
                }
            }
        }
    }

    class SaveImageHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            try {
                WritableImage image = outPutArea.snapshot(null, null);
                BufferedImage bimage = SwingFXUtils.fromFXImage(image, null);
                ImageIO.write(bimage, "png", new File("capture.png"));
            } catch (IOException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Fel!");
                alert.showAndWait();
            }
        }
    }

    class SaveHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            save();
        }
    }

    class ExitHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            stage.fireEvent(new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST));
        }
    }

    class WindowExitHandler implements EventHandler<WindowEvent> {
        @Override
        public void handle(WindowEvent event) {
            if (alertUnsavedChanges()) {
                event.consume();
            }
        }
    }

    class OpenHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            if (!alertUnsavedChanges()) {
                open();
            }
        }
    }

    class FindPathHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            try {
                handleIOException();
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Message");
                alert.setHeaderText("The Path from " + from.getName() + " to " + to.getName() + ":");
                String pathString = findPathStringBuilder();
                if (pathString.isEmpty()) {
                    throw new NullPointerException();
                }
                TextArea text = new TextArea(pathString);
                text.setEditable(false);
                alert.getDialogPane().setContent(text);
                alert.showAndWait();
            } catch (IOException e) {
                alertNotTwoPlacesError();
            } catch (NullPointerException e) {
                alertNoConnection();
            }
        }
    }

    class ShowConnectionHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            try {
                handleIOException();
                MyAlert myAlert = dialogWindow();
                Edge<Location> edge = listGraph.getEdgeBetween(from, to);
                if (edge == null) {
                    throw new IllegalStateException();
                }
                myAlert.getNameField().setText(edge.getName());
                myAlert.getTimeField().setText("" + edge.getWeight());
                myAlert.getNameField().setDisable(true);
                myAlert.getTimeField().setDisable(true);
                myAlert.showAndWait();

            } catch (IOException e) {
                alertNotTwoPlacesError();
            } catch (IllegalStateException e) {
                alertNoConnection();
            }
        }
    }

    class NewPlaceHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            outPutArea.setCursor(Cursor.CROSSHAIR);
            btnNewPlace.setDisable(true);
            outPutArea.setOnMouseClicked(new CreatePlaceHandler());
        }
    }

    class NewConnectionHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            String name;
            int time;
            try {
                handleIOException();
                if (listGraph.getEdgeBetween(from, to) != null) {
                    throw new IllegalStateException();
                }
                MyAlert myAlert = new MyAlert();
                myAlert.setTitle("Connection");
                myAlert.setHeaderText("Connection from " + from.getName() + " to " + to.getName());
                Optional<ButtonType> result = myAlert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.CANCEL) {
                    return;
                }
                if (myAlert.getName().isEmpty() || myAlert.getName() == null) {
                    throw new IllegalArgumentException();
                }
                name = myAlert.getName().strip();
                time = Integer.parseInt(myAlert.getTime());
                createLineBetween(from, to);
                listGraph.connect(from, to, name, time);
                change = true;

            } catch (NumberFormatException e) {
                alertNoNumber();
            } catch (IOException e) {
                alertNotTwoPlacesError();
            } catch (IllegalStateException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Error already connected");
                alert.setHeaderText(null);
                alert.showAndWait();
            } catch (IllegalArgumentException e) {
                alertNoConnection();
            }
        }
    }

    class ChangeConnectionHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            try {
                handleIOException();
                MyAlert myAlert = dialogWindow();
                Edge<Location> edge = listGraph.getEdgeBetween(from, to);
                if (edge == null) {
                    throw new IllegalStateException();
                }
                myAlert.getNameField().setText(edge.getName());
                myAlert.getNameField().setEditable(false);
                Optional<ButtonType> result = myAlert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.CANCEL) {
                    return;
                }
                listGraph.setConnectionWeight(from, to, Integer.parseInt(myAlert.getTime()));
                change = true;
            } catch (IOException e) {
                alertNotTwoPlacesError();
            } catch (IllegalStateException e) {
                alertNoConnection();
            } catch (NumberFormatException e) {
                alertNoNumber();
            }
        }
    }

    class CreatePlaceHandler implements EventHandler<MouseEvent> {
        public void handle(MouseEvent event) {
            TextInputDialog textInputDialog = new TextInputDialog();
            textInputDialog.setHeaderText(null);
            textInputDialog.setTitle("Name");
            textInputDialog.setContentText("Name of place:");
            Optional<String> result = textInputDialog.showAndWait();
            if (result.isPresent()) {
            	Location location = new Location(event.getX(), event.getY(), result.get());
                outPutArea.getChildren().add(location);
                Label label = new Label(result.get());
                label.setLayoutX(event.getX() + 2);
                label.setLayoutY(event.getY() + 2);
                outPutArea.getChildren().add(label);
                listGraph.add(location);
                change = true;
                location.setOnMouseClicked(new CircleClick());
                location.setId(result.get());
            }
            outPutArea.setCursor(Cursor.DEFAULT);
            btnNewPlace.setDisable(false);
            outPutArea.setOnMouseClicked(null);
        }

    }

    class CircleClick implements EventHandler<MouseEvent> {
        public void handle(MouseEvent event) {
        	Location location = (Location) event.getSource();
            if (location.getChangeColor()) {
            	location.setChangeColor(false);
                if (location.equals(from)) {
                    from = null;
                } else {
                    to = null;
                }
            } else if (from == null && location != to) {
                from = location;
                location.setChangeColor(true);
            } else if (to == null && location != from) {
                to = location;
                location.setChangeColor(true);
            }
        }
    }

    private void open() {
        try {
            clearBoard();
            File file = new File("europa.graph");
            BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
            String line;
            String fileRow = bufferedReader.readLine();
            String fileName = fileRow.substring(5).trim();
            addImage(fileName);
            
            String locations = bufferedReader.readLine();
            String[] split = locations.split(";");
            for (int i = 0; i < split.length; i = i + 3) {
                String name = split[i];
                double x = Double.parseDouble(split[1 + i]);
                double y = Double.parseDouble(split[2 + i]);
                Location location = new Location(x, y, name);
                location.setOnMouseClicked(new CircleClick());
                Label label = new Label(location.getName());
                label.setLayoutX(x + 2);
                label.setLayoutY(y + 2);
                outPutArea.getChildren().add(label);
                outPutArea.getChildren().add(location);
                listGraph.add(location);
                location.setId(location.getName());
            }
            while ((line = bufferedReader.readLine()) != null) {
                split = line.split(";");
                String fromDestination = split[0];
                String toDestination = split[1];
                Location fromLocation = findNode(fromDestination);
                Location toLocation = findNode(toDestination);
                String name = split[2];
                int weight = Integer.parseInt(split[3]);
                if (listGraph.getEdgeBetween(fromLocation, toLocation) == null) {
                    listGraph.connect(fromLocation, toLocation, name, weight);
                    createLineBetween(Objects.requireNonNull(fromLocation), Objects.requireNonNull(toLocation));
                }
            }
            bufferedReader.close();
        } catch (FileNotFoundException e) {
            alertCantOpenFile();
        } catch (IOException e) {
            alertIoeException(e);
        }
    }

    private void save() {
        try {
            File file = new File("europa.graph");
            FileWriter fileWriter = new FileWriter(file);
            PrintWriter printWriter = new PrintWriter(fileWriter);
            StringBuilder sb = new StringBuilder();
            printWriter.println("file:europa.gif");
            Collection<Location> locations = listGraph.getNodes();
            int count = 0;
            for (Location node : locations) {
                count++;
                printWriter.print(node.toString());
                if (locations.size() != count) {
                    printWriter.print(";");
                }
                Collection<Edge<Location>> edges = listGraph.getEdgesFrom(node);
                for (Edge<Location> edge : edges) {
                    sb.append("\n").append(node.getName()).append(";").append(edge.getDestination().getName()).append(";")
                            .append(edge.getName()).append(";").append(edge.getWeight());
                }
            }
            change = false;
            printWriter.print(sb);
            printWriter.close();
            fileWriter.close();
        } catch (FileNotFoundException exception) {
            alertCantOpenFile();
        } catch (IOException e) {
            alertIoeException(e);
        }
    }

    private Location findNode(String nodeName) {
        Collection<Location> setLocations = listGraph.getNodes();
        for (Location location : setLocations) {
            if (location.getName().equals(nodeName)) {
                return location;
            }
        }
        return null;
    }

    private MyAlert dialogWindow() {
        MyAlert myAlert = new MyAlert();
        myAlert.setTitle("Connection");
        myAlert.setHeaderText("Connection from " + from.getName() + " to " + to.getName());
        return myAlert;
    }

    private String findPathStringBuilder() {
        Collection<Edge<Location>> path = listGraph.getPath(from, to);
        StringBuilder sb = new StringBuilder();
        int weightCount = 0;
        for (Edge<Location> edge : path) {
            sb.append("\n").append("to ").append(edge.getDestination().getName()).append(" by ").append(edge.getName()).append(" takes ")
                    .append(edge.getWeight());
            weightCount = weightCount + edge.getWeight();
        }
        sb.append("\nTotal ").append(weightCount);
        return sb.toString();
    }

    private void createLineBetween(Location from, Location to) {
        Line line = new Line();
        line.setStartX(from.getCenterX());
        line.setStartY(from.getCenterY());
        line.setEndX(to.getCenterX());
        line.setEndY(to.getCenterY());
        line.setStrokeWidth(3);
        line.setDisable(true);
        outPutArea.getChildren().add(line);
        change = true;
    }

    private void clearBoard() {
    	List<Location> locationsToRemove = new ArrayList<>(listGraph.getNodes());
    	
        for (Location location : locationsToRemove) {
            listGraph.remove(location);
        }

        outPutArea.getChildren().clear();
        from = null;
        to = null;
    }

    private void addImage(String fileName) {
        Image image = new Image(fileName);
        ImageView imageView = new ImageView(image);
        outPutArea.getChildren().add(imageView);
        stage.setHeight(830);
    }

    private void alertNotTwoPlacesError() {
        Alert alert = new Alert(Alert.AlertType.ERROR, "Two places must be selected!");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void alertCantOpenFile() {
        Alert alert = new Alert(Alert.AlertType.ERROR, "Can't open europa!");
        alert.showAndWait();
    }

    private boolean alertUnsavedChanges() {
        if (change) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Unsaved changes, continue anyway?");
            alert.setHeaderText(null);
            alert.setTitle("Warning");
            Optional<ButtonType> result = alert.showAndWait();
            return result.isPresent() && result.get() != ButtonType.OK;
        }
        return false;
    }

    private void handleIOException() throws IOException {
        if (from == null || to == null) {
            throw new IOException();
        }
        if (!from.getChangeColor() && !to.getChangeColor()) {
            throw new IOException();
        }
    }

    private void alertIoeException(IOException e) {
        Alert alert = new Alert(Alert.AlertType.ERROR, "IO_fel: " + e.getMessage());
        alert.showAndWait();
    }

    private void alertNoConnection() {
        Alert alert = new Alert(Alert.AlertType.ERROR, "There's no connection between these two nodes");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void alertNoNumber() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText("Only allowed to use numbers in timefield!");
        alert.showAndWait();
    }
}

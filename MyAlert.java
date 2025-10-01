import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class MyAlert extends Alert{
    private final TextField nameField = new TextField();
    private final TextField timeField = new TextField();


    public MyAlert(){
        super(AlertType.CONFIRMATION);
        GridPane pane = new GridPane();
        pane.setAlignment(Pos.CENTER);
        pane.setVgap(10);
        pane.setHgap(10);
        pane.addRow(0,new Label("Name: "), nameField);
        pane.addRow(1, new Label("Time: "), timeField);
        getDialogPane().setContent(pane);
    }
    public String getName(){
        return nameField.getText();
    }
    public String getTime(){
        return timeField.getText();
    }
    public TextField getNameField(){
        return nameField;
    }
    public TextField getTimeField(){
        return timeField;
    }

}

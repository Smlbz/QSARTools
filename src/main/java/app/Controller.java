package app;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import javafx.util.converter.DoubleStringConverter;
import javafx.util.converter.IntegerStringConverter;
import tools.batchHyperChem;
import tools.batchLoad;
import tools.batchMOPAC;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import static tools.dataProcess.toCSV;


public class Controller {
    @FXML
    private AnchorPane View;

    @FXML
    private Label View_Label;

    @FXML
    private CheckBox CheckBoxLotProduce;

    @FXML
    private HBox ChoiceNumber;

    @FXML
    private TextField TextFieldNumber;

    //窗口初始化以及对窗口大小的监听,对输入文本框的内容监听
    private final ObservableList<TextField> textFields = FXCollections.observableArrayList();
    public static <T> TextFormatter<T> getTextFormatter(StringConverter<T> converter, Predicate<String> filter) {
        return new TextFormatter<>(converter, null, change -> {
            String input = change.getControlNewText();
            if (filter.test(input)) {
                return change;
            } else {
                return null;
            }
        });
    }
    @FXML
    private void initialize() {
        textFields.addAll(View.lookupAll(".text-field-content")
                        .stream()
                        .filter(TextField.class::isInstance)
                        .map(TextField.class::cast)
                        .toList());
        View.widthProperty().addListener((_, _, newWidth) -> {
                double newValue = newWidth.doubleValue() * 315.0 / 800.0;
                View_Label.setLayoutX(newValue);
                if(newValue > 260.0){
                    View.lookupAll("VBox").forEach(node -> {
                        if (node instanceof VBox) {
                            node.setLayoutX(newValue - 260.0);
                        }
                    });
                }

        });
        CheckBoxLotProduce.setSelected(false);
        ChoiceNumber.setDisable(true);
        TextFieldNumber.clear();
        CheckBoxLotProduce.selectedProperty().addListener((_, oldValue, _) -> {
            ChoiceNumber.setDisable(oldValue);
            if(oldValue){
                TextFieldNumber.clear();
            }
        });
        ObservableList<TextField> textDouble = FXCollections.observableArrayList();
        ObservableList<TextField> textInt = FXCollections.observableArrayList();
        textDouble.addAll(View.lookupAll(".text-field-number-double")
                .stream()
                .filter(TextField.class::isInstance)
                .map(TextField.class::cast)
                .toList());
        textInt.addAll(View.lookupAll(".text-field-number-int")
                .stream()
                .filter(TextField.class::isInstance)
                .map(TextField.class::cast)
                .toList());
        StringConverter<Double> converterDouble = new DoubleStringConverter();
        StringConverter<Integer> converterInt = new IntegerStringConverter();
        // 定义一个过滤器，允许数字、小数点、正负号
        Pattern patternDouble = Pattern.compile("^[0-9]*\\.?[0-9]*([Ee][+-]?[0-9]*)?$");
        Pattern patternInt = Pattern.compile("^[0-9]*$");
        for(TextField textField : textDouble){
            Predicate<String> filterDouble = s -> patternDouble.matcher(s).matches();
            TextFormatter<Double> textFormatterDouble = getTextFormatter(converterDouble, filterDouble);
            textField.setTextFormatter(textFormatterDouble);
        }
        for(TextField textField : textInt){
            Predicate<String> filterInt = s -> patternInt.matcher(s).matches();
            TextFormatter<Integer> textFormatterInt = getTextFormatter(converterInt, filterInt);
            textField.setTextFormatter(textFormatterInt);
        }
    }
    //显示切换
    @FXML
    void showView(ActionEvent event) {
        ObservableList<String> viewClass = ((Node) event.getSource()).getStyleClass();
        View.lookupAll("VBox").forEach(node -> {
            if (node instanceof VBox) {
                node.setVisible(false);
                List<String> styleClass = node.getStyleClass();
                if(styleClass.contains(viewClass.getLast())) {
                    node.setVisible(true);
                }
            }
        });
        CheckBoxLotProduce.setSelected(false);
        ChoiceNumber.setDisable(true);
        TextFieldNumber.clear();
        textFields.forEach(TextField::clear);
    }
    @FXML
    void View_put(DragEvent event) {
        event.acceptTransferModes(TransferMode.ANY);
    }
    @FXML
    void View_url(DragEvent event) {
        Dragboard dragboard = event.getDragboard();
        if(dragboard.hasFiles()){
            String path = dragboard.getFiles().getFirst().getAbsolutePath();
            TextField Text = (TextField) event.getSource();
            Text.setText(path);
        }
    }
    @FXML
    void View_reset() {
        CheckBoxLotProduce.setSelected(false);
        ChoiceNumber.setDisable(true);
        TextFieldNumber.clear();
        textFields.forEach(TextField::clear);
    }
    private final List<String> View_data = new ArrayList<>();
    private void nullValueWarningDialog(){
        Alert alert = new Alert(Alert.AlertType.WARNING,"存在空值,请重新填写数据",ButtonType.OK);
        alert.showAndWait();
    }
    @FXML
    void Load(ActionEvent event) {
        ObservableList<String> viewClass = ((Node) event.getSource()).getStyleClass();
        for (Node node : View.lookupAll("VBox")) {
            if (node instanceof VBox) {
                List<String> styleClass = node.getStyleClass();
                if (styleClass.contains(viewClass.getLast())) {
                    ObservableList<TextField> Texts = FXCollections.observableArrayList();
                    Texts.addAll(node.lookupAll(".text-field-content")
                            .stream()
                            .filter(TextField.class::isInstance)
                            .map(TextField.class::cast)
                            .toList());
                    for(TextField text : Texts) {
                        if(text.getText()==null||text.getText().isEmpty()){
                            nullValueWarningDialog();
                            return;
                        }
                        View_data.add(text.getText());
                    }

                    Task<Void> task = getTask(node, viewClass);
                    new Thread(task).start();
                    break;
                }
            }
        }
    }

    private boolean nonDirectory(String... urls){
        for(String url : urls){
            if(!Files.isDirectory(Paths.get(url))){
                return true;
            }
        }
        return false;
    }
    private boolean nonFile(String... urls){
        for(String url : urls){
            if(!Files.isRegularFile(Paths.get(url))){
                return true;
            }
        }
        return false;
    }
    private Task<Void> getTask(Node node, ObservableList<String> viewClass) {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws IOException {
                node.setDisable(true);
                switch(viewClass.getLast()){
                    case "view1":
                        if(nonDirectory(View_data.get(0), View_data.get(1), View_data.get(2))){
                            cancel();
                            break;
                        }
                        batchHyperChem.toZMT(View_data.get(0), View_data.get(1), View_data.get(2));
                        break;
                    case "view2":
                        batchHyperChem.setMolecularMechanics(Integer.parseInt(View_data.get(5)),Double.parseDouble(View_data.get(4)));
                        batchHyperChem.setSemiEmpirical(Integer.parseInt(View_data.get(7)),Double.parseDouble(View_data.get(6)));
                        if(!batchHyperChem.isSetValue()|| nonDirectory(View_data.get(0), View_data.get(1), View_data.get(2), View_data.get(3))){
                            cancel();
                            break;
                        }
                        if(CheckBoxLotProduce.isSelected()){
                            switch(batchHyperChem.createLotScripts(View_data.get(1),View_data.get(0),View_data.get(2),View_data.get(3),Integer.parseInt(TextFieldNumber.getText()))){
                                case 1:
                                    break;
                                case 2:
                                    cancel();
                                    break;
                                case 3:
                                    Alert alert = new Alert(Alert.AlertType.WARNING,"生成个数过多!");
                                    alert.setHeaderText("生成个数超出实际个数!");
                                    alert.showAndWait();
                                    break;
                                default:
                            }

                        }
                        else{
                            if(!batchHyperChem.createScript(View_data.get(1),View_data.get(0),View_data.get(2),View_data.get(3))){
                                cancel();
                                break;
                            }
                        }
                        break;
                    case "view3":
                        if(nonFile(View_data.get(0))||nonDirectory(View_data.get(1))){
                            cancel();
                            break;
                        }
                        batchMOPAC.setURL(View_data.get(0));
                        batchMOPAC.batchProcess(View_data.get(1));
                        break;
                    case "view4":
                        if(nonDirectory(View_data.get(1))){
                            cancel();
                            break;
                        }
                        batchLoad.changePath(View_data.get(0));
                        batchLoad.batchProcess(View_data.get(1),View_data.get(2));
                        break;
                    case "view5":
                        if(nonFile(View_data.get(0))||nonDirectory(View_data.get(1))){
                            cancel();
                            break;
                        }
                        toCSV(View_data.get(0),View_data.get(1)+"\\data.csv");
                        break;
                    default:
                }
                return null;
            }
        };
        task.setOnSucceeded(_ -> {
            View_data.clear();
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "生成完毕！", ButtonType.OK);
            alert.showAndWait();
            node.setDisable(false);
        });
        task.setOnCancelled(_ -> {
            View_data.clear();
            Alert alert = new Alert(Alert.AlertType.ERROR,"生成失败!");
            alert.setHeaderText("请检查路径或数据是否正确!");
            alert.showAndWait();
            node.setDisable(false);
        });
        return task;
    }
    private static File lastSelectedDirectory;
    @FXML
    void DirectoryChoose(ActionEvent event) {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("选择文件夹");
        if(lastSelectedDirectory!=null&&lastSelectedDirectory.isDirectory()){
            chooser.setInitialDirectory(lastSelectedDirectory);
        }
        ObservableList<String> StyleClass = ((Node) event.getSource()).getStyleClass();
        Parent view = ((Node) event.getSource()).getParent();
        File file = chooser.showDialog(((Node)event.getSource()).getScene().getWindow());
        if(file!=null){
            for(Node node : view.lookupAll(".text-field-content")) {
                if(node.getStyleClass().contains(StyleClass.getLast())){
                    ((TextField)node).setText(file.getAbsolutePath());
                    lastSelectedDirectory = file.getParentFile();
                }
            }
        }
    }
    @FXML
    void FileChoose_exe(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择MOPAC程序");
        if(lastSelectedDirectory!=null&&lastSelectedDirectory.isDirectory()){
            chooser.setInitialDirectory(lastSelectedDirectory);
        }
        FileChooser.ExtensionFilter exeFilter = new FileChooser.ExtensionFilter("可执行文件","*.exe","*.EXE");
        chooser.getExtensionFilters().add(exeFilter);
        ObservableList<String> StyleClass = ((Node) event.getSource()).getStyleClass();
        Parent view = ((Node) event.getSource()).getParent();
        File file = chooser.showOpenDialog(((Node)event.getSource()).getScene().getWindow());
        if(file!=null){
            for(Node node : view.lookupAll(".text-field-content")) {
                if(node.getStyleClass().contains(StyleClass.getLast())){
                    ((TextField)node).setText(file.getAbsolutePath());
                    lastSelectedDirectory = file.getParentFile();
                }
            }
        }
    }
    @FXML
    void FileChoose_txt(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择导入文本文件");
        if(lastSelectedDirectory!=null&&lastSelectedDirectory.isDirectory()){
            chooser.setInitialDirectory(lastSelectedDirectory);
        }
        FileChooser.ExtensionFilter txtFilter = new FileChooser.ExtensionFilter("文本文件","*.txt","*.TXT");
        chooser.getExtensionFilters().add(txtFilter);
        ObservableList<String> StyleClass = ((Node) event.getSource()).getStyleClass();
        Parent view = ((Node) event.getSource()).getParent();
        File file = chooser.showOpenDialog(((Node)event.getSource()).getScene().getWindow());
        if(file!=null){
            for(Node node : view.lookupAll(".text-field-content")) {
                if(node.getStyleClass().contains(StyleClass.getLast())){
                    ((TextField)node).setText(file.getAbsolutePath());
                    lastSelectedDirectory = file.getParentFile();
                }
            }
        }
    }
}

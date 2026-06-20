package com.comp306.project.controller;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FormDialog {

    private FormDialog() {
    }

    public static Map<String, String> show(String title, List<FieldSpec> fields) {
        Dialog<Map<String, String>> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(title);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Map<String, Control> controls = new HashMap<>();
        dialog.getDialogPane().setContent(buildForm(fields, controls));

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                Map<String, String> values = new HashMap<>();

                for (FieldSpec field : fields) {
                    Control control = controls.get(field.label());

                    if (control instanceof TextField textField) {
                        values.put(field.label(), textField.getText());
                    } else if (control instanceof ComboBox<?> comboBox) {
                        Object value = comboBox.getValue();
                        values.put(field.label(), value == null ? "" : value.toString());
                    }
                }

                return values;
            }

            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    public static void showMessage(String title, String message) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);

        Label label = new Label(message);
        label.setWrapText(true);
        label.setPadding(new Insets(18));

        dialog.getDialogPane().setContent(label);
        dialog.showAndWait();
    }

    private static Node buildForm(List<FieldSpec> fields, Map<String, Control> controls) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(18));

        for (int i = 0; i < fields.size(); i++) {
            FieldSpec field = fields.get(i);
            grid.add(new Label(field.label()), 0, i);

            if (field.options().isEmpty()) {
                TextField input = new TextField();
                input.setPromptText(field.prompt());
                input.setText(field.value());
                input.setEditable(field.editable());

                controls.put(field.label(), input);
                grid.add(input, 1, i);
            } else {
                ComboBox<String> input = new ComboBox<>();
                input.getItems().addAll(field.options());
                input.setPromptText(field.prompt());
                input.setValue(field.value().isBlank() ? null : field.value());
                input.setDisable(!field.editable());
                input.setMaxWidth(Double.MAX_VALUE);

                controls.put(field.label(), input);
                grid.add(input, 1, i);
            }
        }

        return grid;
    }

    public record FieldSpec(String label, String prompt, String value, boolean editable, List<String> options) {
        public static FieldSpec text(String label, String prompt) {
            return new FieldSpec(label, prompt, "", true, List.of());
        }

        public static FieldSpec fixed(String label, String value) {
            return new FieldSpec(label, "", value, false, List.of());
        }

        public static FieldSpec choice(String label, String prompt, String... options) {
            return new FieldSpec(label, prompt, "", true, List.of(options));
        }
    }
}

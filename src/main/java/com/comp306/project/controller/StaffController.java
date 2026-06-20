package com.comp306.project.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TableView;

public class StaffController {

    @FXML
    private TableView<?> staffTable;

    @FXML
    public void initialize() {
        System.out.println("Staff screen loaded");
    }
}

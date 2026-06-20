module com.comp306.project {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires mysql.connector.j;


    opens com.comp306.project to javafx.fxml;
    opens com.comp306.project.controller to javafx.fxml;
    exports com.comp306.project;
    exports com.comp306.project.controller;
    exports com.comp306.project.model;
    exports com.comp306.project.service;
    exports com.comp306.project.db;
}
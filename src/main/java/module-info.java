module uz.home {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires javafx.graphics;

    opens uz.home to javafx.fxml;
    opens uz.home.controller to javafx.fxml;
    opens uz.home.model to javafx.base;
    
    exports uz.home;
    exports uz.home.controller;
    exports uz.home.model;
    exports uz.home.database;
    exports uz.home.util;
}
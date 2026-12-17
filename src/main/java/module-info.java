module cl.duoc.riffestudio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.riffestudio to javafx.fxml;
    opens cl.duoc.riffestudio.controller to javafx.fxml, javafx.base;
    opens cl.duoc.riffestudio.model to javafx.base;

    exports cl.duoc.riffestudio;
    exports cl.duoc.riffestudio.config;
    exports cl.duoc.riffestudio.exception;
    exports cl.duoc.riffestudio.model;
    exports cl.duoc.riffestudio.dao;
    exports cl.duoc.riffestudio.repository;
    exports cl.duoc.riffestudio.controller;
}

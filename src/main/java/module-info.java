module cl.duoc.biblioteca {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.biblioteca.controller to javafx.fxml;
    opens cl.duoc.biblioteca.model to javafx.base;

    exports cl.duoc.biblioteca;
    exports cl.duoc.biblioteca.controller;
    exports cl.duoc.biblioteca.model;
    exports cl.duoc.biblioteca.dao;
    exports cl.duoc.biblioteca.repository;
    exports cl.duoc.biblioteca.conexion;
}

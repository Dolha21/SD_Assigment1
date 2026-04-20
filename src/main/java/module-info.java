module org.example.sd_assignment1_javafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.mail;
    requires org.postgresql.jdbc;


    // Default exports for the main package
    opens org.example.sd_assignment1_javafx to javafx.fxml;
    exports org.example.sd_assignment1_javafx;

    // The fix: Allow JavaFX to access and use your Controller package
    opens controller to javafx.fxml;
    exports controller;

    // It's also highly recommended to export your model package,
    // otherwise JavaFX ListViews/TableViews can't read your Product properties!
    opens model to javafx.base;
    exports model;
//    exports model.entity;
//    opens model.entity to javafx.base;
//    exports model.repository;
//    opens model.repository to javafx.base;
//    exports model.service;
//    opens model.service to javafx.base;exports model;
}
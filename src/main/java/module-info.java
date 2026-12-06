module toysocialnetwork {
    requires javafx.controls;
    requires  javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires java.desktop;
    opens domain to javafx.base;
    exports  app;
    opens controller to javafx.fxml;

}
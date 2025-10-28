module javafx.demojavafxs3 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.annotation;
    requires spring.boot;
    requires spring.boot.autoconfigure;
    requires spring.context;
    requires spring.beans;
    requires spring.core;
    requires spring.data.jpa;
    requires jakarta.persistence;
    requires java.sql;
    requires org.hibernate.orm.core;
    requires com.microsoft.sqlserver.jdbc;

    // Open packages for reflective access
    opens sum25vietnxse184785 to javafx.fxml, spring.core, spring.beans, spring.context;
    opens sum25vietnxse184785.controller to javafx.fxml, spring.core, spring.beans, spring.context;
    opens sum25vietnxse184785.pojo to org.hibernate.orm.core, spring.core;
    opens sum25vietnxse184785.repository to spring.core, spring.beans, spring.context;
    opens sum25vietnxse184785.service to spring.core, spring.beans, spring.context;


    exports sum25vietnxse184785;
}
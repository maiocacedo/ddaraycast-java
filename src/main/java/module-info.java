// src/main/java/module-info.java
module com.ddaraycast {
    requires javafx.controls;
    requires javafx.graphics;

    exports com.ddaraycast;
    exports com.ddaraycast.core;
    exports com.ddaraycast.ui;
    exports com.ddaraycast.demos;
    exports com.ddaraycast.rendering;
}

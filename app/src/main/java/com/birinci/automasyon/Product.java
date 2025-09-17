package com.birinci.automasyon;


import java.io.Serializable;

public class Product implements Serializable {
    private String id;
    private String name;
    private String serial;
    private String about;

    private String imageName;

    public Product(String id, String name, String serial, String about, String imageName) {
        this.id = id;
        this.name = name;
        this.serial = serial;
        this.about = about;
        this.imageName = imageName;
    }

    public Product(String id, String name, String about, String imageName) {
        this.id = id;
        this.name = name;
        this.serial = serial;
        this.about = about;
        this.imageName = imageName;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSerial() {
        return serial;
    }

    public String getAbout() {
        return about;
    }

    public String getImageName() {
        return imageName;
    }

    @Override
    public String toString() {
        return name + "";

    }
}




package com.birinci.automasyon;


import java.io.Serializable;

public class User implements Serializable {
    private String id;
    private String name;
    private String setatus;

    public User(String id, String name, String setatus) {
        this.id = id;
        this.name = name;
        this.setatus = setatus;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSetatus() {
        return setatus;
    }

    @Override
    public String toString() {
        return name + "";

    }
}




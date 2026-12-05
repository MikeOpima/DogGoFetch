package org.example.doggofetch.pojo;

public class Category extends DatabaseItem {
    // id lives in DatabaseItem. A second private id here was never set, so every category
    // reported id 0 (fixed Dec 2026).
    private String name;

    public Category(int id, String name){
        super(id);
        this.name = name;
    }

//    public Category(String name){
//        this.name = name;
//    }
//
//    public Category(){
//
//    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}

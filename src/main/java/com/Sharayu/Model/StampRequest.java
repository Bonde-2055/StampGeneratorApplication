package com.Sharayu.Model;

//package com.example.stamp.model;

public class StampRequest {
    private String text;
    private String shape; // circle rectangle oval
    private String color; // black blue red
    private int size = 400;

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getShape() { return shape; }
    public void setShape(String shape) { this.shape = shape; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
}

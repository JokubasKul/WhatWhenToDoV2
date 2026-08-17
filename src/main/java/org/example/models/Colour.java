package org.example.models;


public class Colour {

    int colour_id;
    String colour;
    String hex;

    public int getColour_id() {
        return colour_id;
    }
    public void setColour_id(int colour_id) {
        this.colour_id = colour_id;
    }

    public String getColour() {
        return colour;
    }
    public void setColour(String colour) {
        this.colour = colour;
    }

    public String getHex() {return hex;}
    public void setHex(String hex) {
        this.hex = hex;
    }
}

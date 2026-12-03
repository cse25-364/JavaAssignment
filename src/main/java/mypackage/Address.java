/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */

/** A postal address: street, plot number, an optional P O Box, and town. */
public class Address {
    private String street;
    private int plotNumber;
    private String POBox;
    private String town;

    public Address(String street, int plotNumber, String POBox, String town) {
        setStreet(street);
        setPlotNumber(plotNumber);
        setPOBox(POBox);
        setTown(town);
    }

    public String getStreet() { 
        return street; 
    }

    public void setStreet(String street) {
        if (street == null || street.isBlank()) {
            throw new IllegalArgumentException("Please enter the street.");
        }
        this.street = street.trim();
    }

    public int getPlotNumber() {
        return plotNumber;
    }

    public void setPlotNumber(int plotNumber) {
        if (plotNumber <= 0) {
            throw new IllegalArgumentException("The plot number must be greater than zero.");
        }
        this.plotNumber = plotNumber;
    }

    public String getPOBox() { return POBox; }

    /** The P O Box is optional: a missing value is stored as an empty text. */
    public void setPOBox(String POBox) {
        this.POBox = (POBox == null) ? "" : POBox.trim();
    }

    public String getTown() {
        return town; 
    }

    public void setTown(String town) {
        if (town == null || town.isBlank()) {
            throw new IllegalArgumentException("Please enter the town.");
        }
        this.town = town.trim();
    }

    @Override
    public String toString() {
        String box = POBox.isEmpty() ? "" : ", P O Box " + POBox;
        return "Plot " + plotNumber + ", " + street + box + ", " + town;
    }
}


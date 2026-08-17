package org.example.json_operations;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.models.Colour;
import org.example.models.Task;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class OptionOperations {

    ObjectMapper mapper = new ObjectMapper();
    Scanner scanner = new Scanner(System.in);

    File file = new File("data/colours.json");

    List<Colour> colours = mapper.readValue(
            file, new TypeReference<List<Colour>>() {}
    );

    public OptionOperations() throws IOException {}

    public List<Colour> getAllColours() {
        List<Colour> allColours = new ArrayList<>();

        for (Colour colour : colours) {
            allColours.add(colour);
        }
        return allColours;
    }

    public String getColourHex(int colour_id) {

        for (Colour colour : colours) {
            if (colour.getColour_id()==colour_id) {
                return colour.getHex();
            }
        }

        return null;
    }
}

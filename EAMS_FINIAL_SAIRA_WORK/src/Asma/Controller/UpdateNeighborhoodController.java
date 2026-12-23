
package Asma.Controller;

import Asma.Model.NeighborhoodModel;
import java.util.ArrayList;

public class UpdateNeighborhoodController {

    private final NeighborhoodModel model;

    public UpdateNeighborhoodController() {
        model = new NeighborhoodModel();
    }

    // Return all neighborhoods
    public ArrayList<NeighborhoodModel.Neighborhood> getNeighborhoods() {
        return model.getAll();
    }

    // Validate updated neighborhood details
    public String validateNeighborhood(int id, String name, String description) {

        if (name.isEmpty()) {
            return "Please enter a neighborhood name.";
        }

        if (!name.matches("[\\p{L}0-9 -]+")) {
            return "Neighborhood name can contain letters, numbers, spaces and hyphens only.";
        }

        if (name.length() > 50) {
            return "Neighborhood name cannot exceed 50 characters.";
        }

        if (description.isEmpty()) {
            return "Please enter a description.";
        }

        if (description.length() > 150) {
            return "Description cannot exceed 150 characters.";
        }

        // Check whether another neighborhood already uses this name
        NeighborhoodModel.Neighborhood existing = model.findByName(name);

        if (existing != null && existing.getId() != id) {
            return "Another neighborhood already has this name.";
        }

        return null;
    }

    // Update neighborhood through Model
    public void updateNeighborhood(int id, String name, String description) {
        model.updateNeighborhood(id, name, description);
    }
}

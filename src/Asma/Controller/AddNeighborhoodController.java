
package Asma.Controller;

import Asma.Model.NeighborhoodModel;

public class AddNeighborhoodController {

    private final NeighborhoodModel model;

    public AddNeighborhoodController() {
        model = new NeighborhoodModel();
    }

    // Validate neighborhood details
    public String validateNeighborhood(String name, String description) {

        if (name.isEmpty()) {
            return "Please enter a neighborhood name.";
        }

        if (!name.matches("[\\p{L}0-9 -]+")) {
            return "Neighborhood name can only contain letters, numbers, spaces and hyphens.";
        }

        if (name.length() > 50) {
            return "Neighborhood name cannot exceed 50 characters.";
        }

        if (model.findByName(name) != null) {
            return "This neighborhood already exists.";
        }

        if (description.isEmpty()) {
            return "Please enter a description.";
        }

        if (description.length() > 150) {
            return "Description cannot exceed 150 characters.";
        }

        return null;
    }

    // Save neighborhood
    public void saveNeighborhood(String name, String description) {
        model.addNeighborhood(name, description);
    }
}

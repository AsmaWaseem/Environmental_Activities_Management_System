
package Asma.Controller;

import Asma.Model.NeighborhoodModel;
import java.util.ArrayList;

public class RemoveNeighborhoodController {

    private final NeighborhoodModel model;

    public RemoveNeighborhoodController() {
        model = new NeighborhoodModel();
    }

    // Return all neighborhoods
    public ArrayList<NeighborhoodModel.Neighborhood> getNeighborhoods() {
        return model.getAll();
    }

    // Remove selected neighborhood
    public void removeNeighborhood(int id) {
        model.removeNeighborhood(id);
    }
}

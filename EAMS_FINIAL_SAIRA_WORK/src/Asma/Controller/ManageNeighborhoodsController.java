
package Asma.Controller;

import Asma.View.AddNeighborhood;
import Asma.View.RemoveNeighborhood;
import Asma.View.UpdateNeighborhood;

public class ManageNeighborhoodsController {

    // Open Add Neighborhood screen
    public AddNeighborhood openAddNeighborhood() {
        return new AddNeighborhood();
    }

    // Open Remove Neighborhood screen
    public RemoveNeighborhood openRemoveNeighborhood() {
        return new RemoveNeighborhood();
    }

    // Open Update Neighborhood screen
    public UpdateNeighborhood openUpdateNeighborhood() {
        return new UpdateNeighborhood();
    }
}

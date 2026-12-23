
package Saira.Controller;

import Saira.Model.ViewGroupsModel;

import java.sql.SQLException;
import java.util.List;

public class RemoveGroupController {

    private final ViewGroupsModel model;

    public RemoveGroupController() {
        model = new ViewGroupsModel();
    }

    // Return all available groups
    public List<ViewGroupsModel.Group> getGroups()
            throws SQLException {

        return model.getGroups(null);
    }

    // Remove selected group
    public void removeGroup(int groupId) throws SQLException {

        if (groupId <= 0) {
            throw new SQLException("Invalid group selected.");
        }

        model.removeGroup(groupId);
    }
}

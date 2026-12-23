
package Common.Controller;

import Asma.View.CreateGroup;
import Saira.View.RemoveGroup;

public class ManageGroupsController {

    // Open Add Group screen
    public CreateGroup openAddGroup() {
        return new CreateGroup();
    }

    // Open Remove Group screen
    public RemoveGroup openRemoveGroup() {
        return new RemoveGroup();
    }
}

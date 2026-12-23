
package Common.Model;

import java.sql.Connection;
import java.sql.SQLException;

// BaseModel (Common)
// Parent class of every Model class of the project, in the same way that
// BaseScreen is the parent of every screen.
//
// It is the ONLY place that asks DBConnection for a connection and checks it.
// A Model never calls DBConnection itself. It extends BaseModel and writes:
//
//     try (Connection con = connect()) {
//         ... use con ...
//     }
//
// The URL, user name and password are written only once, in DBConnection.
public class BaseModel {

    // Returns an open connection to the database.
    // Throws an SQLException with a clear message if MySQL is not running,
    // so the Model does not need its own "if (con == null)" check.
    // The caller closes the connection (try-with-resources does it automatically).
    protected Connection connect() throws SQLException {

        // DBConnection returns null if the connection failed
        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new SQLException(
                    "Database connection failed. Please check that MySQL (XAMPP) is running.");
        }

        return con;
    }
}

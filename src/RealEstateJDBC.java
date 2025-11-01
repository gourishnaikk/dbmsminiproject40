import java.sql.*;

public class RealEstateJDBC {
    public static void main(String[] args) {
        //  Updated database name
        String url = "jdbc:mysql://localhost:3306/real_estate_management?useSSL=false&serverTimezone=UTC";
        String user = "root";          // change if your MySQL username is different
        String pass = "Akola@123";  // change to your MySQL password

        try {
            // Load JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to database
            Connection con = DriverManager.getConnection(url, user, pass);
            System.out.println(" Connected to real_estate_management successfully!\n");

            Statement stmt = con.createStatement();

            // --- Query 1: Property Details ---
            System.out.println(" Property Details:");
            System.out.println("--------------------------------------------");
            String sql = "SELECT p.Property_id, p.Type, p.Address, p.Price, o.Name AS OwnerName " +
                         "FROM Property p JOIN Owner o ON p.Owner_id = o.Owner_id";
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                System.out.println(
                    "ID: " + rs.getInt("Property_id") +
                    ", Type: " + rs.getString("Type") +
                    ", Address: " + rs.getString("Address") +
                    ", Price: " + rs.getDouble("Price") +
                    ", Owner: " + rs.getString("OwnerName"));
            }

            // --- Query 2: Agent manages which property ---
            System.out.println("\n Agent - Property Mapping:");
            System.out.println("--------------------------------------------");
            String sql2 = "SELECT a.Name AS AgentName, p.Type, p.Address " +
                          "FROM Agent a JOIN Manages m ON a.Agent_id = m.Agent_id " +
                          "JOIN Property p ON m.Property_id = p.Property_id";
            ResultSet rs2 = stmt.executeQuery(sql2);
            while (rs2.next()) {
                System.out.println("Agent: " + rs2.getString("AgentName") +
                                   " manages " + rs2.getString("Type") +
                                   " at " + rs2.getString("Address"));
            }

            con.close();
            System.out.println("\n Connection closed successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

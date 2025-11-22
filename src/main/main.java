package main;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        // Ensure DB connection is ok (optional)
        config.connectDB();
        // Start UI
        login();
    }

    /***********************
     * Login & Main Menu
     ***********************/
    public static void login() {
        config db = new config();
        int choice;
        char cont = 0;

        do {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            if (!sc.hasNextInt()) {
                sc.nextLine();
                System.out.println("Please enter a number.");
                continue;
            }
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter email: ");
                    String em = sc.nextLine().trim();
                    System.out.print("Enter Password: ");
                    String pas = sc.nextLine().trim();

                    String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> result = db.fetchRecords(qry, em, pas);

                    if (result.isEmpty()) {
                        System.out.println("INVALID CREDENTIALS");
                    } else {
                        Map<String, Object> user = result.get(0);
                        String stat = user.get("u_status").toString();
                        String type = user.get("u_type").toString();
                        String uname = user.get("u_name").toString();

                        if (stat.equalsIgnoreCase("Pending")) {
                            System.out.println("Account is Pending, contact the Admin!");
                        } else {
                            System.out.println("LOGIN SUCCESS! Welcome, " + uname);
                            if (type.equalsIgnoreCase("Admin")) {
                                adminDashboard();
                            } else if (type.equalsIgnoreCase("Agent")) {
                                agentDashboard();
                            } else {
                                System.out.println("Unknown user type.");
                            }
                        }
                    }
                    break;

                case 2:
                    registerUser();
                    break;

                case 3:
                    System.out.println("Exiting program...");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

            System.out.print("\nDo you want to continue to main menu? (Y/N): ");
            String a = sc.nextLine().trim();
            cont = (a.isEmpty()) ? 'N' : a.charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
    }

    private static void registerUser() {
        config db = new config();
        System.out.print("Enter user name: ");
        String name = sc.nextLine().trim();

        String email;
        while (true) {
            System.out.print("Enter user email: ");
            email = sc.nextLine().trim();
            String qry = "SELECT * FROM tbl_user WHERE u_email = ?";
            List<Map<String, Object>> res = db.fetchRecords(qry, email);
            if (res.isEmpty()) break;
            System.out.println("Email already exists, enter another.");
        }

        System.out.print("Enter user Type (1 - Admin / 2 - Agent): ");
        int type = readIntInRange(1, 2);
        String tp = (type == 1) ? "Admin" : "Agent";

        System.out.print("Enter Password: ");
        String pass = sc.nextLine().trim();

        String sql = "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
        db.addRecord(sql, name, email, tp, "Pending", pass);
        System.out.println("Registration successful. Wait for admin approval.");
    }

    /***********************
     * Admin Dashboard
     ***********************/
    private static void adminDashboard() {
        config db = new config();
        int resp;
        do {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.println("1. View Users");
            System.out.println("2. Approve Account");
            System.out.println("3. View Customers");
            System.out.println("4. Manage Customers (Update/Delete)");
            System.out.println("5. View Insurances");
            System.out.println("6. Manage Insurances (Update/Delete)");
            System.out.println("7. View Claims");
            System.out.println("8. Approve/Reject Claim");
            System.out.println("9. Logout");
            System.out.print("Enter your choice: ");

            resp = readInt();

            switch (resp) {
                case 1:
                    viewUsers();
                    break;
                case 2:
                    viewUsers();
                    System.out.print("Enter ID to Approve: ");
                    int ids = readInt();
                    String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
                    db.updateRecord(sql, "Approved", ids);
                    System.out.println("User approved!");
                    break;
                case 3:
                    viewCustomers();
                    break;
                case 4:
                    manageCustomers();
                    break;
                case 5:
                    viewInsurance();
                    break;
                case 6:
                    manageInsurances();
                    break;
                case 7:
                    viewClaims();
                    break;
                case 8:
                    approveRejectClaim();
                    break;
                case 9:
                    System.out.println("Logging out of Admin Dashboard...");
                    break;
                default:
                    System.out.println("Invalid option!");
            }

        } while (resp != 9);
    }

    /***********************
     * Agent Dashboard
     ***********************/
    public static void agentDashboard() {
        config db = new config();
        int resp;
        do {
            System.out.println("\n--- AGENT DASHBOARD ---");
            System.out.println("1. Register Customer");
            System.out.println("2. View Customers");
            System.out.println("3. Create Insurance");
            System.out.println("4. View Insurances");
            System.out.println("5. Create Claim");
            System.out.println("6. View Claims");
            System.out.println("7. Logout");
            System.out.print("Enter your Choice: ");

            resp = readInt();

            switch (resp) {
                case 1:
                    createCustomer();
                    break;
                case 2:
                    viewCustomers();
                    break;
                case 3:
                    createInsuranceForCustomer();
                    break;
                case 4:
                    viewInsurance();
                    break;
                case 5:
                    createClaim();
                    break;
                case 6:
                    viewClaims();
                    break;
                case 7:
                    System.out.println("Exiting Agent Dashboard...");
                    break;
                default:
                    System.out.println("Invalid option!");
            }

        } while (resp != 7);
    }

    /***********************
     * Helper: Users
     ***********************/
    public static void viewUsers() {
        config db = new config();
        String Query = "SELECT * FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] cols = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        db.viewRecords(Query, headers, cols);
    }

    /***********************
     * Customers CRUD
     ***********************/
    public static void createCustomer() {
        config db = new config();
        System.out.print("Enter Customer Name: ");
        String cname = sc.nextLine().trim();
        System.out.print("Enter Customer Phone: ");
        String cphone = sc.nextLine().trim();
        System.out.print("Enter Customer Email: ");
        String cemail = sc.nextLine().trim();

        String custsql = "INSERT INTO tbl_customer(c_name, c_phone, c_email) VALUES(?, ?, ?)";
        db.addRecord(custsql, cname, cphone, cemail);
        System.out.println("Customer registered successfully!");
    }

    public static void viewCustomers() {
        config db = new config();
        String q = "SELECT * FROM tbl_customer";
        String[] h = {"ID", "Name", "Phone", "Email"};
        String[] c = {"c_id", "c_name", "c_phone", "c_email"};
        db.viewRecords(q, h, c);
    }

    private static void manageCustomers() {
        config db = new config();
        viewCustomers();
        System.out.println("1. Update Customer");
        System.out.println("2. Delete Customer");
        System.out.print("Choose: ");
        int ch = readInt();

        if (ch == 1) {
            System.out.print("Enter Customer ID to Update: ");
            int id = readInt();
            sc.nextLine();
            System.out.print("Enter New Name: ");
            String name = sc.nextLine().trim();
            System.out.print("Enter New Phone: ");
            String phone = sc.nextLine().trim();
            System.out.print("Enter New Email: ");
            String email = sc.nextLine().trim();

            String sqlUpdate = "UPDATE tbl_customer SET c_name = ?, c_phone = ?, c_email = ? WHERE c_id = ?";
            db.updateRecord(sqlUpdate, name, phone, email, id);
            System.out.println("Customer updated!");
        } else if (ch == 2) {
            System.out.print("Enter Customer ID to Delete: ");
            int id = readInt();
            String sqlDelete = "DELETE FROM tbl_customer WHERE c_id = ?";
            db.deleteRecord(sqlDelete, id);
            System.out.println("Customer deleted!");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    /***********************
     * Insurance CRUD
     ***********************/
    public static void createInsuranceForCustomer() {
        config db = new config();
        viewCustomers();
        System.out.print("Enter Customer ID: ");
        int cid = readInt();

        System.out.println("Choose Insurance Type:");
        System.out.println("1. Life Basic = 1000");
        System.out.println("2. Life Premium = 2000");
        System.out.println("3. Health Insurance = 1500");
        System.out.println("4. Custom Price");
        System.out.print("Select option: ");
        int t = readInt();
        double price = 0;
        String intype = "";

        switch (t) {
            case 1:
                intype = "Life Basic";
                price = 1000;
                break;
            case 2:
                intype = "Life Premium";
                price = 2000;
                break;
            case 3:
                intype = "Health Insurance";
                price = 1500;
                break;
            case 4:
                System.out.print("Enter custom price: ");
                price = readDouble();
                intype = "Custom Plan";
                break;
            default:
                System.out.println("Invalid selection.");
                return;
        }

        String insQuery = "INSERT INTO tbl_insurance(c_id, ins_type, ins_price) VALUES (?, ?, ?)";
        db.addRecord(insQuery, cid, intype, price);
        System.out.println("Insurance created for customer ID " + cid + " | " + intype + " | Price: " + price);
    }

    public static void viewInsurance() {
        config db = new config();
        String q = "SELECT * FROM tbl_insurance";
        String[] h = {"ID", "Customer ID", "Type", "Price"};
        String[] c = {"ins_id", "c_id", "ins_type", "ins_price"};
        db.viewRecords(q, h, c);
    }

    private static void manageInsurances() {
        config db = new config();
        viewInsurance();
        System.out.println("1. Update Insurance");
        System.out.println("2. Delete Insurance");
        System.out.print("Choose: ");
        int ch = readInt();

        if (ch == 1) {
            System.out.print("Enter Insurance ID to Update: ");
            int id = readInt();
            sc.nextLine();
            System.out.print("Enter New Type: ");
            String type = sc.nextLine().trim();
            System.out.print("Enter New Price: ");
            double price = readDouble();

            String sqlUpdate = "UPDATE tbl_insurance SET ins_type = ?, ins_price = ? WHERE ins_id = ?";
            db.updateRecord(sqlUpdate, type, price, id);
            System.out.println("Insurance updated!");
        } else if (ch == 2) {
            System.out.print("Enter Insurance ID to Delete: ");
            int id = readInt();
            String sqlDelete = "DELETE FROM tbl_insurance WHERE ins_id = ?";
            db.deleteRecord(sqlDelete, id);
            System.out.println("Insurance deleted!");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    /***********************
     * Claims
     ***********************/
    public static void createClaim() {
        config db = new config();
        viewInsurance();
        System.out.print("Enter Insurance ID to Claim: ");
        int insid = readInt();
        sc.nextLine();
        System.out.print("Enter claim note/description: ");
        String note = sc.nextLine().trim();

        String claimSql = "INSERT INTO tbl_claims(ins_id, claim_status, claim_note) VALUES (?, ?, ?)";
        db.addRecord(claimSql, insid, "Pending", note);
        System.out.println("Claim Created! Status: Pending");
    }

    public static void viewClaims() {
        config db = new config();
        String q = "SELECT * FROM tbl_claims";
        String[] h = {"Claim ID", "Insurance ID", "Status", "Note"};
        String[] c = {"claim_id", "ins_id", "claim_status", "claim_note"};
        db.viewRecords(q, h, c);
    }

    private static void approveRejectClaim() {
        config db = new config();
        viewClaims();
        System.out.print("Enter Claim ID to process: ");
        int id = readInt();
        System.out.println("1. Approve");
        System.out.println("2. Reject");
        System.out.print("Choose: ");
        int ch = readInt();
        String status = (ch == 1) ? "Approved" : (ch == 2) ? "Rejected" : null;
        if (status == null) {
            System.out.println("Invalid choice.");
            return;
        }
        String sql = "UPDATE tbl_claims SET claim_status = ? WHERE claim_id = ?";
        db.updateRecord(sql, status, id);
        System.out.println("Claim " + id + " set to " + status);
    }

    /***********************
     * Utility Methods
     ***********************/
    private static int readInt() {
        while (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.print("Please enter a valid integer: ");
        }
        int v = sc.nextInt();
        sc.nextLine(); // consume newline
        return v;
    }

    private static int readIntInRange(int min, int max) {
        int v = readInt();
        while (v < min || v > max) {
            System.out.print("Enter a value between " + min + " and " + max + ": ");
            v = readInt();
        }
        return v;
    }

    private static double readDouble() {
        while (!sc.hasNextDouble()) {
            sc.nextLine();
            System.out.print("Please enter a valid number: ");
        }
        double d = sc.nextDouble();
        sc.nextLine(); // consume newline
        return d;
    }
}

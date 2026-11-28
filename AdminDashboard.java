package ui;

import exceptions.ComplaintNotFoundException;
import model.*;
import service.ComplaintService;
import service.UserService;

import java.util.ArrayList;
import java.util.Map;

public class AdminDashboard {
    public static void adminDashboard(Admin admin, ConsoleInput sc, ComplaintService complaintService, UserService userService){

    int choice;

    do {
        System.out.println("\n========== ADMIN DASHBOARD ==========");
        System.out.println("Welcome, " + admin.getName());

        System.out.println("1. View All Complaints");
        System.out.println("2. Assign Complaint to Department");
        System.out.println("3. View Complaint Statistics");
        System.out.println("4. Logout");

        System.out.print("Enter your choice: ");
        choice = sc.readInt();

        switch(choice){

            case 1: {
                ArrayList<Complaint> allComplaints = complaintService.getAllComplaints();

                if(allComplaints.isEmpty()) {
                    System.out.println("\nNo complaints have been submitted yet!");
                }
                else {
                    System.out.println("\n========== ALL COMPLAINTS ==========");
                    ArrayList<String[]> rows = new ArrayList<>();
                    for (Complaint c : allComplaints) {
                        rows.add(new String[] {
                            String.valueOf(c.getComplaintId()), String.valueOf(c.getStudentId()),
                            c.getComplaintCategory().toString(), c.getSubcategory().getDisplayName(),
                            c.getDescription(), c.getComplaintStatus().toString(),
                            c.getAssignedDepartment() == null ? "Not assigned" : c.getAssignedDepartment().toString()
                        });
                    }
                    printComplaintTable(new String[] {"ID", "Student ID", "Category", "Subcategory", "Description", "Status", "Department"}, rows);
                }

                break;
            }

            case 2: {
                System.out.print("\nEnter Complaint ID: ");
                int complaintId = sc.readInt();
                System.out.println("Select Department:");
                ComplaintCategory[] departments = ComplaintCategory.values();
                for(int i = 0; i < departments.length; i++){
                    System.out.println((i + 1) + ". " + departments[i]);
                }
                System.out.print("Enter department choice: ");
                int departmentChoice = sc.readInt();
                if(departmentChoice < 1 || departmentChoice > departments.length){
                    System.out.println("Invalid department choice!");
                    break;
                }

                try{
                    Authority generalAuthority = userService.getAuthorityByEmail("authority@resolve360.com");
                    if(generalAuthority == null){
                        System.out.println("Shared authority account is unavailable.");
                        break;
                    }
                    complaintService.assignComplaintToDepartment(complaintId, generalAuthority.getUserId(), departments[departmentChoice - 1]);
                    System.out.println("Complaint assigned to " + departments[departmentChoice - 1] + " department!");
                }
                catch(ComplaintNotFoundException | IllegalArgumentException e){
                    System.out.println(e.getMessage());
                }

                break;
            }
                

            case 3: {
                Map<ComplaintStatus, Long> counts = complaintService.getComplaintStatistics();
                long total = 0;
                for (Long count : counts.values()) {
                    total = total + count;
                }

                System.out.println("\n===== COMPLAINT STATISTICS =====");
                System.out.println("Total Complaints: " + total);
                System.out.println("Pending: " + counts.get(ComplaintStatus.PENDING));
                System.out.println("In Progress: " + counts.get(ComplaintStatus.IN_PROGRESS));
                System.out.println("Resolved: " + counts.get(ComplaintStatus.RESOLVED));
                System.out.println("Reopened: " + counts.get(ComplaintStatus.REOPENED));
                System.out.println("Cancelled: " + counts.get(ComplaintStatus.CANCELLED));
                break;
            }

            case 4:
                System.out.println("Logging out...");
                break;

            default:
                System.out.println("Invalid choice. Try Again!");
        }

    } while(choice != 4);
    }

    private static void printComplaintTable(String[] headers, ArrayList<String[]> rows) {
        int[] widths = new int[headers.length];
        for (int column = 0; column < headers.length; column++) {
            widths[column] = Math.min(headers[column].length(), 32);
            for (String[] row : rows) {
                if (column < row.length && row[column] != null) {
                    widths[column] = Math.min(32, Math.max(widths[column], row[column].length()));
                }
            }
        }
        for (int rowNumber = -1; rowNumber < rows.size(); rowNumber++) {
            if (rowNumber == -1) printTableBorder(widths);
            String[] row = rowNumber == -1 ? headers : rows.get(rowNumber);
            System.out.print("|");
            for (int column = 0; column < widths.length; column++) {
                String text = column < row.length && row[column] != null ? row[column] : "";
                if (text.length() > widths[column]) text = text.substring(0, widths[column] - 3) + "...";
                System.out.printf(" %-" + widths[column] + "s |", text);
            }
            System.out.println();
            if (rowNumber == -1 || rowNumber == rows.size() - 1) printTableBorder(widths);
        }
    }

    private static void printTableBorder(int[] widths) {
        System.out.print("+");
        for (int width : widths) System.out.print("-".repeat(width + 2) + "+");
        System.out.println();
    }
}

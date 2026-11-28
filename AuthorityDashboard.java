package ui;

import exceptions.*;
import model.*;
import service.ComplaintService;

import java.util.ArrayList;

public class AuthorityDashboard {
    public static void authorityDashboard(Authority authority, ConsoleInput sc, ComplaintService complaintService){

        int choice;

        do{
            System.out.println("\n========== AUTHORITY DASHBOARD ==========");
            System.out.println("Welcome, " + authority.getName());

            System.out.println("1. View Assigned Complaints");
            System.out.println("2. Update Complaint Status");
            System.out.println("3. Logout");

            System.out.print("Enter your choice: ");
            choice = sc.readInt();

            switch(choice){
                
                case 1: {

                    ArrayList<Complaint> assignedComplaints =
                        complaintService.getAssignedComplaints(authority.getUserId());

                    if(assignedComplaints.isEmpty()){
                        System.out.println("\nNo complaints have been submitted yet!");
                    }
                    else{
                        System.out.println("\n====== ASSIGNED COMPLAINTS ======");
                        ArrayList<String[]> rows = new ArrayList<>();
                        for (Complaint c : assignedComplaints) {
                            rows.add(new String[] {
                                String.valueOf(c.getComplaintId()), String.valueOf(c.getStudentId()),
                                c.getComplaintCategory().toString(),
                                c.getAssignedDepartment() == null ? "Not assigned" : c.getAssignedDepartment().toString(),
                                c.getSubcategory().getDisplayName(), c.getDescription(), c.getComplaintStatus().toString()
                            });
                        }
                        printComplaintTable(new String[] {"ID", "Student ID", "Category", "Department", "Subcategory", "Description", "Status"}, rows);
                    }

                    break;
                }
                    

                case 2: {
                    System.out.print("\nEnter Complaint ID: ");
                    int complaintId = sc.readInt();

                    System.out.println("\nSelect New Status:");
                    System.out.println("1. In Progress");
                    System.out.println("2. Resolved");

                    System.out.print("Enter your choice: ");
                    int statusChoice = sc.readInt();

                    ComplaintStatus newStatus = null;

                    switch(statusChoice) {
                        case 1:
                            newStatus = ComplaintStatus.IN_PROGRESS;
                            break;

                        case 2:
                            newStatus = ComplaintStatus.RESOLVED;
                            break;

                        default:
                            System.out.println("Invalid status choice!");
                            break;
                    }

                    if(newStatus == null) break;
                    try{
                        complaintService.updateComplaintStatus(complaintId, authority.getUserId(), newStatus);
                        System.out.println("Complaint status updated successfully!");
                    }
                    catch(ComplaintNotFoundException | UnauthorizedComplaintAccessException | InvalidComplaintStatusException e){
                        System.out.println(e.getMessage());
                    }
                    
                    break;
                }

                case 3:
                    System.out.println("Logging out...");
                    break;

                default:
                    System.out.println("Invalid choice. Try Again!");
            }
        }
        while(choice !=3);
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

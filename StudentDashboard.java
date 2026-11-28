package ui;

import exceptions.*;
import model.*;
import service.ComplaintService;

import java.util.ArrayList;

public class StudentDashboard {
    public static void studentDashboard(Student student, ConsoleInput sc, ComplaintService complaintService){

        int choice;
        
        do {

        System.out.println("\n===========STUDENT DASHBOARD===========");
        System.out.println("Welcome to the Student Dashboard, " + student.getName());
        System.out.println("1. Submit Complaint");
        System.out.println("2. View My Complaints");
        System.out.println("3. Cancel Complaint");
        System.out.println("4. Reopen Complaint");
        System.out.println("5. Logout");

        System.out.print("Enter your Choice: ");
        choice = sc.readInt();

        switch(choice){

            case 1: {
                System.out.println("\n====== SUBMIT COMPLAINT ======");
                System.out.println("Select Complaint Category:");
                
                System.out.println("1. Electricity");
                System.out.println("2. Water");
                System.out.println("3. Mess");
                System.out.println("4. Cleanliness");
                System.out.println("5. Hostel");
                
                System.out.print("Enter your choice: ");
                int categoryChoice = sc.readInt(); 
                
                ComplaintCategory category = null;

        switch(categoryChoice) {

            case 1:
                category = ComplaintCategory.ELECTRICITY;
                break;
            case 2:
                category = ComplaintCategory.WATER;
                break;
            case 3:
                category = ComplaintCategory.MESS;
                break;
            case 4:
                category = ComplaintCategory.CLEANLINESS;
                break;
            case 5:
                category = ComplaintCategory.HOSTEL;
                break;
            default:
                System.out.println("Invalid category choice!");
            }
            if(category==null){
                break;
            }
            ArrayList<ComplaintSubcategory> subcategories = new ArrayList<>();

            for(ComplaintSubcategory sub : ComplaintSubcategory.values()) { 
                if(sub.getCategory() == category) {
                    subcategories.add(sub);
                }
            }
            System.out.println("\nSelect Complaint Subcategory:");

            for(int i = 0; i < subcategories.size(); i++) {
                System.out.println((i + 1) + ". " + subcategories.get(i).getDisplayName());
            }

            System.out.print("Enter your choice: ");
            int subcategoryChoice = sc.readInt();

            if(subcategoryChoice < 1 || subcategoryChoice > subcategories.size()) {
                System.out.println("Invalid subcategory choice!");
                break;
            }

            ComplaintSubcategory subcategory = subcategories.get(subcategoryChoice - 1);

            System.out.print("Enter Complaint Description: ");
            String description = sc.readLine();

            try{

            Complaint complaint = complaintService.submitComplaint(
                student.getUserId(),
                category,
                subcategory,
                description
            );

            System.out.println("\nComplaint submitted successfully!");
            System.out.println("Your Complaint ID: " + complaint.getComplaintId());
            System.out.println("Status: " + complaint.getComplaintStatus());
        }
        catch(IllegalArgumentException e){
            System.out.println(e.getMessage());
        }

            break;
        }
                
            case 2: {
                ArrayList<Complaint> myComplaints =
                complaintService.getStudentComplaints(student.getUserId());

                if(myComplaints.isEmpty()) {
                    System.out.println("\nNo complaints found!");
                }
                else {
                    System.out.println("\n====== MY COMPLAINTS ======");
                    ArrayList<String[]> rows = new ArrayList<>();
                    for (Complaint c : myComplaints) {
                        rows.add(new String[] {
                            String.valueOf(c.getComplaintId()), c.getComplaintCategory().toString(),
                            c.getSubcategory().getDisplayName(), c.getDescription(), c.getComplaintStatus().toString()
                        });
                    }
                    printComplaintTable(new String[] {"ID", "Category", "Subcategory", "Description", "Status"}, rows);
                }

                break;
            }

            case 3: {
                System.out.print("\nEnter Complaint ID to cancel: ");
                int complaintId = sc.readInt();
                try {
                    complaintService.cancelComplaint(student.getUserId(), complaintId);
                    System.out.println("Complaint cancelled successfully!");
                }
                catch(ComplaintNotFoundException | UnauthorizedComplaintAccessException | InvalidComplaintStatusException e) {
                    System.out.println(e.getMessage());
                }

                break;
            }

            case 4: {

                System.out.print("Enter Complaint ID to Reopen: ");
                int complaintId = sc.readInt();

                try{
                    complaintService.reopenComplaint(student.getUserId(), complaintId);
                
                System.out.println("Complaint reopened successfully!");
                }

                catch(ComplaintNotFoundException | UnauthorizedComplaintAccessException | InvalidComplaintStatusException e){
                    System.out.println(e.getMessage());
                }

                break;
            }

            case 5:
                System.out.println("Logging out...");
                break;

            default:
                System.out.println("Invalid choice. Try Again!");
        }
            
        } 
        while (choice!=5);
        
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
            if (rowNumber == -1) {
                printTableBorder(widths);
            }
            String[] row = rowNumber == -1 ? headers : rows.get(rowNumber);
            System.out.print("|");
            for (int column = 0; column < widths.length; column++) {
                String text = column < row.length && row[column] != null ? row[column] : "";
                if (text.length() > widths[column]) {
                    text = text.substring(0, widths[column] - 3) + "...";
                }
                System.out.printf(" %-" + widths[column] + "s |", text);
            }
            System.out.println();
            if (rowNumber == -1 || rowNumber == rows.size() - 1) {
                printTableBorder(widths);
            }
        }
    }

    private static void printTableBorder(int[] widths) {
        System.out.print("+");
        for (int width : widths) {
            System.out.print("-".repeat(width + 2) + "+");
        }
        System.out.println();
    }
}

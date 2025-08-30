package com.hello.echocare;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// A class representing the integration of the hearing analyzer with school systems.
public class SchoolIntegrationActivity extends AppCompatActivity {

    // A map to store student records by their ID
    private Map<String, StudentRecord> studentRecords;

    // Constructor to initialize the school integration system
    public SchoolIntegrationActivity() {
        this.studentRecords = new HashMap<>();
    }

    // Method to add a new student record
    public void addStudentRecord(String studentId, String name, int age, String grade) {
        if (!studentRecords.containsKey(studentId)) {
            StudentRecord newRecord = new StudentRecord(studentId, name, age, grade);
            studentRecords.put(studentId, newRecord);
            System.out.println("Student record added successfully for " + name);
        } else {
            System.out.println("Student record already exists for ID: " + studentId);
        }
    }

    // Method to schedule a hearing test for a student
    public void scheduleTest(String studentId, String date) {
        StudentRecord student = studentRecords.get(studentId);
        if (student != null) {
            student.scheduleTest(date);
            System.out.println("Hearing test scheduled for " + student.getName() + " on " + date);
        } else {
            System.out.println("Student not found with ID: " + studentId);
        }
    }

    // Method to generate a report for a specific student
    public void generateReport(String studentId) {
        StudentRecord student = studentRecords.get(studentId);
        if (student != null) {
            String report = student.generateReport();
            System.out.println(report);
        } else {
            System.out.println("Student not found with ID: " + studentId);
        }
    }

    // Method to notify parents or guardians
    public void notifyParents(String studentId, String message) {
        StudentRecord student = studentRecords.get(studentId);
        if (student != null) {
            System.out.println("Notification sent to parents of " + student.getName() + ": " + message);
        } else {
            System.out.println("Student not found with ID: " + studentId);
        }
    }

    // Inner class to represent a student's record
    private class StudentRecord {
        private String studentId;
        private String name;
        private int age;
        private String grade;
        private List<String> testDates;
        private List<String> testResults;

        public StudentRecord(String studentId, String name, int age, String grade) {
            this.studentId = studentId;
            this.name = name;
            this.age = age;
            this.grade = grade;
            this.testDates = new ArrayList<>();
            this.testResults = new ArrayList<>();
        }

        public String getName() {
            return name;
        }

        // Method to schedule a hearing test for the student
        public void scheduleTest(String date) {
            testDates.add(date);
        }

        // Method to generate a hearing test report for the student
        public String generateReport() {
            StringBuilder report = new StringBuilder();
            report.append("Hearing Test Report for ").append(name).append(" (ID: ").append(studentId).append(")\n");
            report.append("Grade: ").append(grade).append("\n");
            report.append("Tests Scheduled:\n");
            for (String date : testDates) {
                report.append(" - ").append(date).append("\n");
            }
            return report.toString();
        }
    }

    // Main method for testing purposes
    public static void main(String[] args) {
        SchoolIntegrationActivity schoolIntegration = new SchoolIntegrationActivity();
        schoolIntegration.addStudentRecord("S001", "Alice Johnson", 12, "6th Grade");
        schoolIntegration.scheduleTest("S001", "2024-09-15");
        schoolIntegration.generateReport("S001");
        schoolIntegration.notifyParents("S001", "Please remind Alice to attend her scheduled hearing test.");
    }
}

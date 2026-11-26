
import java.util.*;
import java.io.*;

// Student Class
class Student {
    String id;
    String name;
    String department;

    Student(String id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public String toString() {
        return "ID: " + id + " | Name: " + name +
               " | Department: " + department;
    }
}

// Faculty Class
class Faculty {
    String id;
    String name;
    String department;

    Faculty(String id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public String toString() {
        return "ID: " + id + " | Name: " + name +
               " | Department: " + department;
    }
}

// Course Class
class Course {
    String id;
    String name;
    int credits;

    Course(String id, String name, int credits) {
        this.id = id;
        this.name = name;
        this.credits = credits;
    }

    public String toString() {
        return "ID: " + id + " | Course: " + name +
               " | Credits: " + credits;
    }
}

// Undo Action Class
class UndoAction {
    String type;
    Object record;

    UndoAction(String type, Object record) {
        this.type = type;
        this.record = record;
    }
}

// Graph Class for Course Relationships
class CourseGraph {
    HashMap<String, ArrayList<String>> graph = new HashMap<>();

    void addCourse(String courseId) {
        graph.putIfAbsent(courseId, new ArrayList<String>());
    }

    void addRelationship(String course1, String course2) {

        if (!graph.containsKey(course1) ||
            !graph.containsKey(course2)) {

            System.out.println("Invalid course ID.");
            return;
        }

        if (course1.equals(course2)) {
            System.out.println("A course cannot be related to itself.");
            return;
        }

        if (graph.get(course1).contains(course2)) {
            System.out.println("Relationship already exists.");
            return;
        }

        graph.get(course1).add(course2);
        graph.get(course2).add(course1);

        System.out.println("Course relationship added successfully.");
    }

    void displayGraph() {

        if (graph.isEmpty()) {
            System.out.println("No courses available in graph.");
            return;
        }

        System.out.println("\n--- COURSE RELATIONSHIPS ---");

        for (String course : graph.keySet()) {
            System.out.println(course + " -> " + graph.get(course));
        }
    }

    void searchRelationship(String courseId) {

        if (!graph.containsKey(courseId)) {
            System.out.println("Course not found in graph.");
            return;
        }

        System.out.println("Related courses of " + courseId + ":");

        ArrayList<String> connections = graph.get(courseId);

        if (connections.isEmpty()) {
            System.out.println("No related courses found.");
        } else {
            for (String related : connections) {
                System.out.println(related);
            }
        }
    }
}

// Main Class
public class college_management_system {

    static LinkedList<Student> students = new LinkedList<>();
    static LinkedList<Faculty> facultyList = new LinkedList<>();
    static LinkedList<Course> courses = new LinkedList<>();

    static Stack<UndoAction> undoStack = new Stack<>();
    static Queue<String> serviceQueue = new LinkedList<>();

    static CourseGraph courseGraph = new CourseGraph();

    static ArrayList<String> operationHistory = new ArrayList<>();

    static Scanner sc = new Scanner(System.in);

    static final String FILE_NAME = "college_data.txt";

    // Generate Unique ID
    static String generateID(String prefix, int start) {

        int max = start - 1;

        for (Student s : students) {
            if (prefix.equals("ST")) {
                max = Math.max(max, getNumber(s.id));
            }
        }

        for (Faculty f : facultyList) {
            if (prefix.equals("F")) {
                max = Math.max(max, getNumber(f.id));
            }
        }

        for (Course c : courses) {
            if (prefix.equals("C")) {
                max = Math.max(max, getNumber(c.id));
            }
        }

        return prefix + (max + 1);
    }

    static int getNumber(String id) {
        try {
            return Integer.parseInt(id.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    // Check Duplicate ID
    static boolean isIDAvailable(String id) {

        for (Student s : students) {
            if (s.id.equalsIgnoreCase(id)) return false;
        }

        for (Faculty f : facultyList) {
            if (f.id.equalsIgnoreCase(id)) return false;
        }

        for (Course c : courses) {
            if (c.id.equalsIgnoreCase(id)) return false;
        }

        return true;
    }

    // Input Methods
    static String readString(String message) {

        while (true) {
            System.out.print(message);
            String input = sc.nextLine().trim();

            if (!input.isEmpty() && !input.contains("|")) {
                return input;
            }

            System.out.println("Invalid input. Please try again.");
        }
    }

    static int readInt(String message) {

        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Add Student
    static void addStudent() {

        System.out.println("\n--- ADD STUDENT ---");

        String name = readString("Enter student name: ");
        String department = readString("Enter department: ");

        String id = generateID("ST", 101);

        Student student = new Student(id, name, department);

        students.add(student);

        undoStack.push(new UndoAction("STUDENT", student));

        operationHistory.add("Added student " + name);

        System.out.println("Student added. ID: " + id + " | " + name);
    }

    // Search Student
    static void searchStudent() {

        String id = readString("Enter student ID: ");

        for (Student s : students) {

            if (s.id.equalsIgnoreCase(id)) {
                System.out.println(s);
                return;
            }
        }

        System.out.println("Student " + id + " not found.");
    }

    // Display Students
    static void displayStudents() {

        System.out.println("\n--- STUDENT RECORDS ---");

        if (students.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        for (Student s : students) {
            System.out.println(s);
        }
    }

    // Add Faculty
    static void addFaculty() {

        System.out.println("\n--- ADD FACULTY ---");

        String name = readString("Enter faculty name: ");
        String department = readString("Enter department: ");

        String id = generateID("F", 101);

        Faculty faculty = new Faculty(id, name, department);

        facultyList.add(faculty);

        undoStack.push(new UndoAction("FACULTY", faculty));

        operationHistory.add("Added faculty " + name);

        System.out.println("Faculty added. ID: " + id + " | " + name);
    }

    // Search Faculty
    static void searchFaculty() {

        String id = readString("Enter faculty ID: ");

        for (Faculty f : facultyList) {

            if (f.id.equalsIgnoreCase(id)) {
                System.out.println(f);
                return;
            }
        }

        System.out.println("Faculty " + id + " not found.");
    }

    // Display Faculty
    static void displayFaculty() {

        System.out.println("\n--- FACULTY RECORDS ---");

        if (facultyList.isEmpty()) {
            System.out.println("No faculty records available.");
            return;
        }

        for (Faculty f : facultyList) {
            System.out.println(f);
        }
    }

    // Add Course
    static void addCourse() {

        System.out.println("\n--- ADD COURSE ---");

        String name = readString("Enter course name: ");

        int credits;

        do {
            credits = readInt("Enter course credits: ");

            if (credits <= 0) {
                System.out.println("Credits must be greater than zero.");
            }

        } while (credits <= 0);

        String id = generateID("C", 101);

        Course course = new Course(id, name, credits);

        courses.add(course);

        courseGraph.addCourse(id);

        undoStack.push(new UndoAction("COURSE", course));

        operationHistory.add("Added course " + name);

        System.out.println("Course added. ID: " + id + " | " + name);
    }

    // Search Course
    static void searchCourse() {

        String id = readString("Enter course ID: ");

        for (Course c : courses) {

            if (c.id.equalsIgnoreCase(id)) {
                System.out.println(c);
                return;
            }
        }

        System.out.println("Course " + id + " not found.");
    }

    // Display Courses
    static void displayCourses() {

        System.out.println("\n--- COURSE RECORDS ---");

        if (courses.isEmpty()) {
            System.out.println("No course records available.");
            return;
        }

        for (Course c : courses) {
            System.out.println(c);
        }
    }

    // Undo Last Addition
    static void undoOperation() {

        if (undoStack.isEmpty()) {
            System.out.println("No operation available to undo.");
            return;
        }

        UndoAction action = undoStack.pop();

        if (action.type.equals("STUDENT")) {

            Student s = (Student) action.record;
            students.remove(s);

            System.out.println("Last operation undone: Add student " + s.name);
        }

        else if (action.type.equals("FACULTY")) {

            Faculty f = (Faculty) action.record;
            facultyList.remove(f);

            System.out.println("Last operation undone: Add faculty " + f.name);
        }

        else if (action.type.equals("COURSE")) {

            Course c = (Course) action.record;

            courses.remove(c);
            courseGraph.graph.remove(c.id);

            for (ArrayList<String> connections : courseGraph.graph.values()) {
                connections.remove(c.id);
            }

            System.out.println("Last operation undone: Add course " + c.name);
        }
    }

    // Add Service Request
    static void addServiceRequest() {

        String request = readString("Enter service request: ");

        serviceQueue.offer(request);

        System.out.println("Service request added successfully.");
    }

    // Process Next Service Request
    static void processServiceRequest() {

        if (serviceQueue.isEmpty()) {
            System.out.println("No pending service requests.");
            return;
        }

        String request = serviceQueue.poll();

        System.out.println("Processing request: " + request);
        System.out.println("Service request completed.");
    }

    // Display Pending Requests
    static void displayServiceRequests() {

        System.out.println("\n--- PENDING SERVICE REQUESTS ---");

        if (serviceQueue.isEmpty()) {
            System.out.println("No pending service requests.");
            return;
        }

        for (String request : serviceQueue) {
            System.out.println(request);
        }
    }

    // Add Course Relationship
    static void addCourseRelationship() {

        String course1 = readString("Enter first course ID: ");
        String course2 = readString("Enter second course ID: ");

        courseGraph.addRelationship(course1, course2);
    }

    // Search Course Relationship
    static void searchCourseRelationship() {

        String id = readString("Enter course ID: ");

        courseGraph.searchRelationship(id);
    }

    // Display Course Graph
    static void displayCourseGraph() {
        courseGraph.displayGraph();
    }

    // Save Data to File
    static void saveData() {

        try (BufferedWriter writer =
             new BufferedWriter(new FileWriter(FILE_NAME))) {

            // Save Students
            for (Student s : students) {
                writer.write("STUDENT|" + s.id + "|" + s.name +
                             "|" + s.department);
                writer.newLine();
            }

            // Save Faculty
            for (Faculty f : facultyList) {
                writer.write("FACULTY|" + f.id + "|" + f.name +
                             "|" + f.department);
                writer.newLine();
            }

            // Save Courses
            for (Course c : courses) {
                writer.write("COURSE|" + c.id + "|" + c.name +
                             "|" + c.credits);
                writer.newLine();
            }

            // Save Graph Relationships
            for (String course : courseGraph.graph.keySet()) {

                for (String related : courseGraph.graph.get(course)) {

                    if (course.compareTo(related) < 0) {
                        writer.write("EDGE|" + course + "|" + related);
                        writer.newLine();
                    }
                }
            }

            System.out.println("Data saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // Load Data from File
    static void loadData() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No previous data found. Starting fresh.");
            return;
        }

        try (BufferedReader reader =
             new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length < 3) {
                    continue;
                }

                switch (data[0]) {

                    case "STUDENT":

                        if (data.length >= 4 &&
                            isIDAvailable(data[1])) {

                            students.add(new Student(
                                data[1], data[2], data[3]
                            ));
                        }
                        break;

                    case "FACULTY":

                        if (data.length >= 4 &&
                            isIDAvailable(data[1])) {

                            facultyList.add(new Faculty(
                                data[1], data[2], data[3]
                            ));
                        }
                        break;

                    case "COURSE":

                        if (data.length >= 4 &&
                            isIDAvailable(data[1])) {

                            int credits = Integer.parseInt(data[3]);

                            courses.add(new Course(
                                data[1], data[2], credits
                            ));

                            courseGraph.addCourse(data[1]);
                        }
                        break;

                    case "EDGE":

                        if (data.length >= 3) {
                            courseGraph.addRelationship(
                                data[1], data[2]
                            );
                        }
                        break;
                }
            }

            System.out.println("Previous records loaded successfully.");

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    // Student Menu
    static void studentMenu() {

        while (true) {

            System.out.println("\n===== STUDENT MANAGEMENT =====");
            System.out.println("1. Add Student");
            System.out.println("2. Search Student");
            System.out.println("3. Display Students");
            System.out.println("4. Back to Main Menu");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    addStudent();
                    break;

                case 2:
                    searchStudent();
                    break;

                case 3:
                    displayStudents();
                    break;

                case 4:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // Faculty Menu
    static void facultyMenu() {

        while (true) {

            System.out.println("\n===== FACULTY MANAGEMENT =====");
            System.out.println("1. Add Faculty");
            System.out.println("2. Search Faculty");
            System.out.println("3. Display Faculty");
            System.out.println("4. Back to Main Menu");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    addFaculty();
                    break;

                case 2:
                    searchFaculty();
                    break;

                case 3:
                    displayFaculty();
                    break;

                case 4:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // Course Menu
    static void courseMenu() {

        while (true) {

            System.out.println("\n===== COURSE MANAGEMENT =====");
            System.out.println("1. Add Course");
            System.out.println("2. Search Course");
            System.out.println("3. Display Courses");
            System.out.println("4. Back to Main Menu");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    addCourse();
                    break;

                case 2:
                    searchCourse();
                    break;

                case 3:
                    displayCourses();
                    break;

                case 4:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // Service Request Menu
    static void serviceMenu() {

        while (true) {

            System.out.println("\n===== SERVICE REQUEST MANAGEMENT =====");
            System.out.println("1. Add Service Request");
            System.out.println("2. Process Next Request");
            System.out.println("3. Display Pending Requests");
            System.out.println("4. Back to Main Menu");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    addServiceRequest();
                    break;

                case 2:
                    processServiceRequest();
                    break;

                case 3:
                    displayServiceRequests();
                    break;

                case 4:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // Graph Menu
    static void graphMenu() {

        while (true) {

            System.out.println("\n===== COURSE GRAPH MANAGEMENT =====");
            System.out.println("1. Add Course Relationship");
            System.out.println("2. Search Course Relationships");
            System.out.println("3. Display Course Graph");
            System.out.println("4. Back to Main Menu");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    addCourseRelationship();
                    break;

                case 2:
                    searchCourseRelationship();
                    break;

                case 3:
                    displayCourseGraph();
                    break;

                case 4:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // Main Method
    public static void main(String[] args) {

        loadData();

        System.out.println("\n======================================");
        System.out.println("       COLLEGE MANAGEMENT SYSTEM");
        System.out.println("======================================");

        while (true) {

            System.out.println("\n============== MAIN MENU ==============");
            System.out.println("1. Student Management");
            System.out.println("2. Faculty Management");
            System.out.println("3. Course Management");
            System.out.println("4. Undo Last Operation");
            System.out.println("5. Service Request Management");
            System.out.println("6. Course Graph Management");
            System.out.println("7. Save Data");
            System.out.println("8. Exit");
            System.out.println("=======================================");

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    studentMenu();
                    break;

                case 2:
                    facultyMenu();
                    break;

                case 3:
                    courseMenu();
                    break;

                case 4:
                    undoOperation();
                    break;

                case 5:
                    serviceMenu();
                    break;

                case 6:
                    graphMenu();
                    break;

                case 7:
                    saveData();
                    break;

                case 8:
                    saveData();
                    System.out.println("Thank you for using College Management System.");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}



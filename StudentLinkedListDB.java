import java.io.*;
import java.util.*;

class Node {
    Map<String, String> data;
    Node next;

    Node(Map<String, String> data) {
        this.data = data;
        this.next = null;
    }
}

class LinkedListDB {
    Node head;

    public void append(Map<String, String> data) {
        Node newNode = new Node(data);
        if (head == null) {
            head = newNode;
            return;
        }
        Node cur = head;
        while (cur.next != null) {
            cur = cur.next;
        }
        cur.next = newNode;
    }

    public void printFirstN(int n) {
        Node cur = head;
        int c = 0;
        while (cur != null && c < n) {
            System.out.println(cur.data);
            cur = cur.next;
            c++;
        }
    }

    public static LinkedListDB fromList(List<Map<String, String>> list) {
        LinkedListDB db = new LinkedListDB();
        for (Map<String, String> m : list) db.append(m);
        return db;
    }
}

public class StudentLinkedListDB {

    // ---- CSV LOAD ----
    public static List<Map<String, String>> loadCSV(String filename) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        List<Map<String, String>> rows = new ArrayList<>();
        String[] headers = null;

        String line;
        int rowCount = 0;
        while ((line = br.readLine()) != null) {
            String[] parts = parseCSVLine(line);
            if (headers == null) {
                headers = parts;
            } else {
                Map<String, String> row = new LinkedHashMap<>();
                for (int i = 0; i < headers.length && i < parts.length; i++) {
                    row.put(headers[i], parts[i]);
                }
                rows.add(row);
            }
        }
        br.close();
        return rows;
    }

    // Handles quoted fields
    private static String[] parseCSVLine(String line) {
        List<String> tokens = new ArrayList<>();
        boolean inQuotes = false; 
        StringBuilder sb = new StringBuilder();

        for (char ch : line.toCharArray()) {
            if (ch == '\"') inQuotes = !inQuotes;
            else if (ch == ',' && !inQuotes) { tokens.add(sb.toString()); sb.setLength(0); }
            else sb.append(ch);
        }
        tokens.add(sb.toString());
        return tokens.toArray(new String[0]);
    }

    // ---- BUBBLE SORT ----
    public static void bubbleSort(LinkedListDB db, String key) {
        if (db.head == null || db.head.next == null) return;
        boolean changed = true;
        while (changed) {
            changed = false;
            Node prev = null, cur = db.head, next = cur.next;
            while (next != null) {
                String val1 = cur.data.get(key);
                String val2 = next.data.get(key);
                if (val1.compareTo(val2) > 0) {
                    changed = true;
                    if (prev != null) prev.next = next;
                    else db.head = next;
                    cur.next = next.next;
                    next.next = cur;

                    prev = next;
                    next = cur.next;
                } else {
                    prev = cur;
                    cur = next;
                    next = next.next;
                }
            }
        }
    }

    // ---- INSERTION SORT ----
    public static void insertionSort(LinkedListDB db, String key) {
        Node sorted = null;
        Node cur = db.head;
        while (cur != null) {
            Node nextNode = cur.next;
            sorted = sortedInsert(sorted, cur, key);
            cur = nextNode;
        }
        db.head = sorted;
    }

    private static Node sortedInsert(Node head, Node node, String key) {
        if (head == null || node.data.get(key).compareTo(head.data.get(key)) < 0) {
            node.next = head;
            return node;
        }
        Node cur = head;
        while (cur.next != null && cur.next.data.get(key).compareTo(node.data.get(key)) < 0) cur = cur.next;
        node.next = cur.next;
        cur.next = node;
        return head;
    }

    // ---- EXPORT TO CSV VIA RECURSION ----
    public static void exportToCsvRec(Node node, BufferedWriter writer, List<String> headers) throws IOException {
        if (node != null) {
            for (int i = 0; i < headers.size(); i++) {
                writer.write(node.data.get(headers.get(i)));
                if (i < headers.size()-1) writer.write(",");
            }
            writer.newLine();
            exportToCsvRec(node.next, writer, headers);
        }
    }

    public static void exportLLToCsv(LinkedListDB db, String filename, List<String> headers) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(filename));
        for (int i = 0; i < headers.size(); i++) {
            bw.write(headers.get(i));
            if (i < headers.size()-1) bw.write(",");
        }
        bw.newLine();
        exportToCsvRec(db.head, bw, headers);
        bw.close();
    }

    // ---- MAIN METHOD ----
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        String inputFile = "student-data.csv";  // Change path if needed

        System.out.println("Loading CSV from file: " + inputFile);
        List<Map<String, String>> rows = loadCSV(inputFile);
        if (rows.isEmpty()) { 
            System.out.println("No data loaded."); 
            return; 
        }

        LinkedListDB db = LinkedListDB.fromList(rows);

        // Show fields and prompt sort key and algorithm
        List<String> fieldnames = new ArrayList<>(rows.get(0).keySet());
        System.out.println("Available columns: " + fieldnames);
        System.out.print("Enter column name to sort by: ");
        String key = sc.nextLine().trim();

        System.out.print("Choose sorting algorithm (bubble/insertion): ");
        String algo = sc.nextLine().toLowerCase().trim();

        if (!fieldnames.contains(key)) {
            System.out.println("Invalid key.");
            return;
        }

        if (algo.equals("bubble")) {
            bubbleSort(db, key);
            exportLLToCsv(db, "students_bubble_sorted.csv", fieldnames);
            System.out.println("Sorted using bubble sort, exported to students_bubble_sorted.csv");
        } else if (algo.equals("insertion")) {
            insertionSort(db, key);
            exportLLToCsv(db, "students_insertion_sorted.csv", fieldnames);
            System.out.println("Sorted using insertion sort, exported to students_insertion_sorted.csv");
        } else {
            System.out.println("Invalid sorting algorithm.");
            return;
        }

        // Preview some output
        System.out.println("First 5 sorted rows:");
        db.printFirstN(5);
    }
}

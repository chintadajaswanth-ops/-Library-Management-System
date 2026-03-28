

import java.util.Scanner;

// Linked List for Issued Books
class IssueNode {
    int bookID;
    int memberID;
    IssueNode next;

    IssueNode(int bID, int mID) {
        bookID = bID;
        memberID = mID;
        next = null;
    }
}

// Stack Node for Undo Operations
class StackNode {
    String operation;
    int bookID;
    int memberID;
    StackNode next;

    StackNode(String op, int bID, int mID) {
        operation = op;
        bookID = bID;
        memberID = mID;
        next = null;
    }
}

// Queue Node for Waiting List
class QueueNode {
    int memberID;
    QueueNode next;

    QueueNode(int mID) {
        memberID = mID;
        next = null;
    }
}

public class dsaproject2 {

    static final int MAX_BOOKS = 100;
    static final int MAX_MEMBERS = 50;

    static int[] bookIDs = new int[MAX_BOOKS];
    static String[] bookTitles = new String[MAX_BOOKS];
    static String[] bookAuthors = new String[MAX_BOOKS];
    static int[] rackNumbers = new int[MAX_BOOKS];

    static int[] memberIDs = new int[MAX_MEMBERS];
    static int[] borrowCount = new int[MAX_MEMBERS];

    static int bookCount = 0;
    static int memberCount = 0;

    static IssueNode head = null;
    static StackNode top = null;

    // Queue pointers
    static QueueNode front = null;
    static QueueNode rear = null;

    // ---------------- STACK ----------------

    static void push(String operation, int bookID, int memberID) {
        StackNode newNode = new StackNode(operation, bookID, memberID);
        newNode.next = top;
        top = newNode;
    }

    static StackNode pop() {
        if (top == null)
            return null;

        StackNode temp = top;
        top = top.next;
        return temp;
    }

    static void undoOperation() {

        StackNode last = pop();

        if (last == null) {
            System.out.println("No operation to undo.");
            return;
        }

        if (last.operation.equals("ISSUE")) {
            removeIssuedBook(last.bookID);
            System.out.println("Undo Successful: Issue Reversed.");
        }

        else if (last.operation.equals("RETURN")) {
            issueBookWithoutStack(last.bookID, last.memberID);
            System.out.println("Undo Successful: Return Reversed.");
        }
    }

    // ---------------- QUEUE ----------------

    static void enqueue(int memberID) {

        QueueNode newNode = new QueueNode(memberID);

        if (rear == null) {
            front = rear = newNode;
        }

        else {
            rear.next = newNode;
            rear = newNode;
        }

        System.out.println("Member added to waiting list.");
    }

    static int dequeue() {

        if (front == null)
            return -1;

        int memberID = front.memberID;
        front = front.next;

        if (front == null)
            rear = null;

        return memberID;
    }

    static void displayQueue() {

        if (front == null) {
            System.out.println("No waiting members.");
            return;
        }

        QueueNode temp = front;

        System.out.print("Waiting List: ");

        while (temp != null) {
            System.out.print(temp.memberID + " -> ");
            temp = temp.next;
        }

        System.out.println("NULL");
    }

    // ---------------- BOOK METHODS ----------------

    static void addBook(int id, String title, String author, int rack) {

        if (bookCount < MAX_BOOKS) {

            bookIDs[bookCount] = id;
            bookTitles[bookCount] = title;
            bookAuthors[bookCount] = author;
            rackNumbers[bookCount] = rack;

            bookCount++;

            System.out.println("Book added successfully.");
        }
    }

    static void addMember(int id) {

        if (memberCount < MAX_MEMBERS) {

            memberIDs[memberCount] = id;
            borrowCount[memberCount] = 0;

            memberCount++;

            System.out.println("Member added successfully.");
        }
    }

    static void issueBook(int bookID, int memberID) {
[28-03-2026 09:15] 2510080046-M.Balaji: IssueNode temp = head;

        while (temp != null) {

            if (temp.bookID == bookID) {
                System.out.println("Book already issued! Added to waiting queue.");
                enqueue(memberID);
                return;
            }

            temp = temp.next;
        }

        IssueNode newNode = new IssueNode(bookID, memberID);

        newNode.next = head;
        head = newNode;

        increaseBorrowCount(memberID);

        push("ISSUE", bookID, memberID);

        System.out.println("Book issued successfully.");
    }

    static void issueBookWithoutStack(int bookID, int memberID) {

        IssueNode newNode = new IssueNode(bookID, memberID);

        newNode.next = head;
        head = newNode;

        increaseBorrowCount(memberID);
    }

    static void returnBook(int bookID) {

        IssueNode temp = head;
        IssueNode prev = null;

        while (temp != null && temp.bookID != bookID) {

            prev = temp;
            temp = temp.next;
        }

        if (temp == null) {
            System.out.println("Book not found in issued list.");
            return;
        }

        if (prev == null)
            head = temp.next;

        else
            prev.next = temp.next;

        push("RETURN", temp.bookID, temp.memberID);

        System.out.println("Book returned successfully.");

        int nextMember = dequeue();

        if (nextMember != -1) {

            System.out.println("Book issued to waiting member: " + nextMember);

            issueBookWithoutStack(bookID, nextMember);
        }
    }

    static void removeIssuedBook(int bookID) {

        IssueNode temp = head;
        IssueNode prev = null;

        while (temp != null && temp.bookID != bookID) {

            prev = temp;
            temp = temp.next;
        }

        if (temp == null)
            return;

        if (prev == null)
            head = temp.next;

        else
            prev.next = temp.next;
    }

    static void increaseBorrowCount(int memberID) {

        for (int i = 0; i < memberCount; i++) {

            if (memberIDs[i] == memberID) {

                borrowCount[i]++;

                break;
            }
        }
    }

    // ---------------- SORTING ----------------

    static void sortBooksByTitle() {

        for (int i = 0; i < bookCount - 1; i++) {

            for (int j = 0; j < bookCount - i - 1; j++) {

                if (bookTitles[j].compareToIgnoreCase(bookTitles[j + 1]) > 0) {

                    swapBooks(j, j + 1);
                }
            }
        }

        displayBooks();
    }

    static void sortBooksByAuthor() {

        for (int i = 0; i < bookCount - 1; i++) {

            for (int j = 0; j < bookCount - i - 1; j++) {

                if (bookAuthors[j].compareToIgnoreCase(bookAuthors[j + 1]) > 0) {

                    swapBooks(j, j + 1);
                }
            }
        }

        displayBooks();
    }

    static void swapBooks(int i, int j) {

        int tempID = bookIDs[i];
        bookIDs[i] = bookIDs[j];
        bookIDs[j] = tempID;

        String tempTitle = bookTitles[i];
        bookTitles[i] = bookTitles[j];
        bookTitles[j] = tempTitle;

        String tempAuthor = bookAuthors[i];
        bookAuthors[i] = bookAuthors[j];
        bookAuthors[j] = tempAuthor;

        int tempRack = rackNumbers[i];
        rackNumbers[i] = rackNumbers[j];
        rackNumbers[j] = tempRack;
    }

    static void sortMembersByBorrowCount() {

        for (int i = 0; i < memberCount - 1; i++) {

            for (int j = 0; j < memberCount - i - 1; j++) {

                if (borrowCount[j] < borrowCount[j + 1]) {

                    int tempID = memberIDs[j];
                    memberIDs[j] = memberIDs[j + 1];
                    memberIDs[j + 1] = tempID;

                    int tempBorrow = borrowCount[j];
                    borrowCount[j] = borrowCount[j + 1];
                    borrowCount[j + 1] = tempBorrow;
                }
            }
        }

        displayMembers();
    }

    static void displayBooks() {
[28-03-2026 09:15] 2510080046-M.Balaji: for (int i = 0; i < bookCount; i++) {

            System.out.println(
                    "ID: " + bookIDs[i] +
                    " | Title: " + bookTitles[i] +
                    " | Author: " + bookAuthors[i] +
                    " | Rack: " + rackNumbers[i]);
        }
    }

    static void displayMembers() {

        for (int i = 0; i < memberCount; i++) {

            System.out.println(
                    "Member ID: " + memberIDs[i] +
                    " | Borrow Count: " + borrowCount[i]);
        }
    }

    // ---------------- MAIN ----------------

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int choice;

        do {

            System.out.println("\n===== Library Management System =====");

            System.out.println("1. Add Book");
            System.out.println("2. Add Member");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. Undo Last Operation");
            System.out.println("6. Sort Books by Title");
            System.out.println("7. Sort Books by Author");
            System.out.println("8. Sort Members by Borrow Frequency");
            System.out.println("9. Display Waiting Queue");
            System.out.println("10. Exit");

            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter Book ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Title: ");
                    String title = sc.nextLine();

                    System.out.print("Enter Author: ");
                    String author = sc.nextLine();

                    System.out.print("Enter Rack Number: ");
                    int rack = sc.nextInt();

                    addBook(id, title, author, rack);
                    break;

                case 2:
                    System.out.print("Enter Member ID: ");
                    int memID = sc.nextInt();
                    addMember(memID);
                    break;

                case 3:
                    System.out.print("Enter Book ID: ");
                    int bID = sc.nextInt();

                    System.out.print("Enter Member ID: ");
                    int mID = sc.nextInt();

                    issueBook(bID, mID);
                    break;

                case 4:
                    System.out.print("Enter Book ID to return: ");
                    int retID = sc.nextInt();
                    returnBook(retID);
                    break;

                case 5:
                    undoOperation();
                    break;

                case 6:
                    sortBooksByTitle();
                    break;

                case 7:
                    sortBooksByAuthor();
                    break;

                case 8:
                    sortMembersByBorrowCount();
                    break;

                case 9:
                    displayQueue();
                    break;

                case 10:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 10);

        sc.close();
    }
}
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

public class LibraryManagementSystem extends JFrame {

    private static final Color BG_NAVY = new Color(0x0A, 0x1F, 0x44);
    private static final Color BOX_NAVY = new Color(0x15, 0x32, 0x5C);
    private static final Color SIDEBAR_NAVY = new Color(0x08, 0x18, 0x36);
    private static final Color BTN_SKY = new Color(0x4A, 0x90, 0xE2);
    private static final Color BTN_SKY_HOVER = new Color(0x2E, 0x6F, 0xC4);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color TEXT_BLACK = Color.BLACK;
    private static final Color CONTENT_BG_WHITE = Color.WHITE;
    private static final Color MSG_BORDER_COLOR = new Color(220, 220, 220);

    private static final int PENALTY_PER_DAY = 5;

    private List<User> users;
    private User currentUser;

    private List<Book> books;
    private List<Transaction> transactions;
    private List<ReturnedBook> returnedBooks;
    private List<OverdueReport> overdueReports;
    private List<InboxMessage> inbox;

    private CardLayout mainCardLayout;
    private JPanel mainContainer;
    private JPanel loginPage;
    private JPanel dashboard;

    private JTextField staffIdField;
    private JPasswordField passwordField;

    private JLabel loggedInAsLabel;
    private JPanel inboxPanel;
    private CardLayout contentCardLayout;
    private JPanel mainContentPanel;

    private JComboBox<String> filterGenre;
    private JComboBox<String> filterSubject;
    private JComboBox<String> filterGrade;
    private JTextField filterName;
    private BookTableModel bookTableModel;
    private JTable bookTable;
    

    private JTextField newBookIdField;
    private JTextField newBookNameField;
    private JTextField newBookGenreField;
    private JTextField newBookSubjectField;
    private JTextField newBookGradeField;
    private JTextField newBookAuthorField;
    private JTextField newBookCopiesField;

    private JTextField tIdNumberField;
    private JTextField tBookIdField;
    private JTextField tBorrowDateField;
    private JTextField tDueDateField;
    private BorrowedTableModel borrowedTableModel;
    private ReturnedTableModel returnedTableModel;
    private JTable borrowedTable;
    private JTable returnedTable;
    private CardLayout transactionTablesLayout;
    private JPanel transactionTablesPanel;
    private JPanel transactionFormPanel;

    private ReportTableModel reportTableModel;

    private static class User {
        String id;
        String password;
        String role;
        public User(String id, String password, String role) {
            this.id = id;
            this.password = password;
            this.role = role;
        }
    }

    //ENCAPSULATION: The internal data of a Book name, copies, etc.


    private static class Book {
        int id; String name, genre, subject, grade, author; int copies;
        public Book(int id, String n, String g, String s, String gr, String a, int c) {
            this.id = id; this.name = n; this.genre = g; this.subject = s;
            this.grade = gr; this.author = a; this.copies = c;
        }
    }

     private static class Transaction {
        String idNumber; int bookID; LocalDate borrowDate, dueDate;
        String staffID;
        public Transaction(String id, int bId, LocalDate bDate, LocalDate dDate, String sId) {
            this.idNumber = id; this.bookID = bId; this.borrowDate = bDate; this.dueDate = dDate;
            this.staffID = sId;
        }
    }

    private static class ReturnedBook {
        String idNumber; int bookID; LocalDate returnDate;
        String staffID; 
        public ReturnedBook(String id, int bId, LocalDate rDate, String sId) { 
            this.idNumber = id; 
            this.bookID = bId; 
            this.returnDate = rDate;
            this.staffID = sId; 
        }
    }

    private static class OverdueReport {
        String idNumber; int bookID; LocalDate borrowDate, dueDate; String returnDate; long daysLate;
        public OverdueReport(String id, int bId, LocalDate bDate, LocalDate dDate, String rDate, long dLate) {
            this.idNumber = id; this.bookID = bId; this.borrowDate = bDate; this.dueDate = dDate; this.returnDate = rDate; this.daysLate = dLate;
        }
    }

    private static class InboxMessage {
        String name, genre, subject, grade, author; int copies;
        public InboxMessage(String n, String g, String s, String gr, String a, int c) {
            this.name = n; this.genre = g; this.subject = s; this.grade = gr; this.author = a; this.copies = c;
        }
    }

    public LibraryManagementSystem() {
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);

        initializeData();

        mainCardLayout = new CardLayout();
        mainContainer = new JPanel(mainCardLayout);

        createLoginPage();

        mainContainer.add(loginPage, "LOGIN");

        add(mainContainer);
        mainCardLayout.show(mainContainer, "LOGIN");
    }

    private void initializeData() {
        users = new ArrayList<>();
        users.add(new User("admin", "1234", "admin"));
        users.add(new User("staff", "5678", "staff"));
        users.add(new User("carl", "carl", "staff"));
        
        books = new ArrayList<>(List.of(
            new Book(1, "Algebra Fundamentals", "Education", "Math", "Grade 7", "John Smith", 10),
            new Book(2, "World History", "Education", "History", "Grade 8", "Maria Cruz", 8),
            new Book(3, "Biology Basics", "Science", "Biology", "Grade 9", "Dr. Lee", 12),
            new Book(4, "Chemistry Essentials", "Science", "Chemistry", "Grade 10", "Prof. Santos", 6),
            new Book(5, "Physics for Senior High", "Science", "Physics", "Grade 11", "A. Tan", 9),
            new Book(6, "Literature Classics", "Literature", "English", "Grade 12", "Emily Reyes", 7),
            new Book(7, "Computer Programming 1", "Technology", "Programming", "Grade 11", "R. Villanueva", 5),
            new Book(8, "Database Management", "Technology", "IT", "Grade 12", "K. Lopez", 6),
            new Book(9, "Trigonometry", "Education", "Math", "Grade 9", "H. Garcia", 11),
            new Book(10, "World Geography", "Education", "Geography", "Grade 8", "S. Dela Cruz", 4)
        ));
        transactions = new ArrayList<>();
        returnedBooks = new ArrayList<>();
        overdueReports = new ArrayList<>();
        inbox = new ArrayList<>();
    }

    private void createLoginPage() {
        loginPage = new JPanel(new GridBagLayout());
        loginPage.setBackground(BG_NAVY);
        GridBagConstraints gbc = new GridBagConstraints();
    
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(BG_NAVY);
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 20));
    
        try {
            ImageIcon originalIcon = new ImageIcon("c:/Users/ASUS TUF A15/Documents/test/LOGO-removebg-preview.png");
            Image originalImage = originalIcon.getImage();
            Image scaledImage = originalImage.getScaledInstance(90, 90, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(scaledImage));
            headerPanel.add(logoLabel);
        } catch (Exception e) {
            System.err.println("Error loading logo image. Please ensure 'LOGO-removebg-preview.png' is in the project folder.");
            JLabel placeholderLogo = new JLabel("LOGO");
            placeholderLogo.setForeground(TEXT_WHITE);
            placeholderLogo.setFont(new Font("Arial", Font.BOLD, 24));
            headerPanel.add(placeholderLogo);
        }
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(BG_NAVY);
    
        JLabel schoolName = new JLabel("Carmen National High School");
        schoolName.setForeground(TEXT_WHITE);
        schoolName.setFont(new Font("Arial", Font.BOLD, 28));
        schoolName.setAlignmentX(Component.LEFT_ALIGNMENT);
    
        JLabel systemTitle = new JLabel(" Library Management System");
        systemTitle.setForeground(TEXT_WHITE);
        systemTitle.setFont(new Font("Arial", Font.PLAIN, 18));
        systemTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
    
        textPanel.add(schoolName);
        textPanel.add(systemTitle);
    
        headerPanel.add(textPanel);
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
    
        JPanel loginBox = new JPanel();
        loginBox.setLayout(new BoxLayout(loginBox, BoxLayout.Y_AXIS));
        loginBox.setBackground(BOX_NAVY);
        loginBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        loginBox.setMaximumSize(new Dimension(350, 300));
        loginBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel title = new JLabel("Login");
        title.setForeground(TEXT_WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
    
        staffIdField = new JTextField(20);
        passwordField = new JPasswordField(20);
        styleTextField(staffIdField, "Enter ID Number");
        styleTextField(passwordField, "Enter Password");
        
    
        JButton loginButton = createStyledButton("Log In");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> login());
    
        loginBox.add(title);
        loginBox.add(Box.createRigidArea(new Dimension(0, 20)));
        loginBox.add(staffIdField);
        loginBox.add(Box.createRigidArea(new Dimension(0, 10)));
        loginBox.add(passwordField);
        loginBox.add(Box.createRigidArea(new Dimension(0, 20)));
        loginBox.add(loginButton);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 15, 0); 
        gbc.anchor = GridBagConstraints.CENTER;
        loginPage.add(headerPanel, gbc);
    
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        loginPage.add(loginBox, gbc);
    }

    private void createDashboard() {
        dashboard = new JPanel(new BorderLayout());
        dashboard.setBackground(CONTENT_BG_WHITE);

        dashboard.add(createDashboardHeader(), BorderLayout.NORTH);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_NAVY);
        sidebar.setForeground(TEXT_WHITE);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        sidebar.add(createSidebarLabel("STAFF PROFILE", Font.BOLD, 16));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(createSidebarLabel("Librarian", Font.BOLD, 12));
        loggedInAsLabel = createSidebarLabel("Logged in as:", Font.PLAIN, 12);
        sidebar.add(loggedInAsLabel);
        sidebar.add(Box.createVerticalStrut(25));

        sidebar.add(createSidebarLabel("DASHBOARD", Font.BOLD, 16));
        sidebar.add(Box.createVerticalStrut(5));
        JButton inventoryButton = createSidebarButton("BOOK INVENTORY");
        inventoryButton.addActionListener(e -> showPage("inventory"));
        sidebar.add(inventoryButton);
        sidebar.add(Box.createVerticalStrut(10));
        JButton transactionsButton = createSidebarButton("TRANSACTIONS");
        transactionsButton.addActionListener(e -> showPage("transactions"));
        sidebar.add(transactionsButton);
        sidebar.add(Box.createVerticalStrut(10));
        JButton reportsButton = createSidebarButton("REPORTS");
        reportsButton.addActionListener(e -> showPage("reports"));
        sidebar.add(reportsButton);
        sidebar.add(Box.createVerticalStrut(25));

        sidebar.add(createSidebarLabel("INBOX", Font.BOLD, 16));
        sidebar.add(Box.createVerticalStrut(5));
        inboxPanel = new JPanel();
        inboxPanel.setLayout(new BoxLayout(inboxPanel, BoxLayout.Y_AXIS));
        inboxPanel.setBackground(SIDEBAR_NAVY);

        JScrollPane inboxScrollPane = new JScrollPane(inboxPanel);
        inboxScrollPane.getViewport().setBackground(SIDEBAR_NAVY);
        inboxScrollPane.setBorder(null);
        inboxScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(inboxScrollPane);

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = createSidebarButton("LOG OUT");
        logoutButton.addActionListener(e -> logout());
        sidebar.add(logoutButton);

        dashboard.add(sidebar, BorderLayout.WEST);

        contentCardLayout = new CardLayout();
        mainContentPanel = new JPanel(contentCardLayout);
        mainContentPanel.setBackground(CONTENT_BG_WHITE);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        mainContentPanel.add(createWelcomePanel(), "welcome");
        mainContentPanel.add(createInventoryPanel(), "inventory");
        mainContentPanel.add(createTransactionsPanel(), "transactions");
        mainContentPanel.add(createReportsPanel(), "reports");

        dashboard.add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createDashboardHeader() {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(BG_NAVY);
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 10)); 
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 0));
    
        try {
            ImageIcon originalIcon = new ImageIcon("c:/Users/ASUS TUF A15/Documents/test/LOGO-removebg-preview.png");
            Image originalImage = originalIcon.getImage();
            Image scaledImage = originalImage.getScaledInstance(90, 90, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(scaledImage));
            headerPanel.add(logoLabel);
        } catch (Exception e) {
            System.err.println("Error loading logo image. Please ensure 'LOGO-removebg-preview.png' is in the project folder.");
            JLabel placeholderLogo = new JLabel("LOGO");
            placeholderLogo.setForeground(TEXT_WHITE);
            placeholderLogo.setFont(new Font("Arial", Font.BOLD, 20));
            headerPanel.add(placeholderLogo);
        }
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(BG_NAVY);
    
        JLabel schoolName = new JLabel("Carmen National High School");
        schoolName.setForeground(TEXT_WHITE);
        schoolName.setFont(new Font("Arial", Font.BOLD, 28));
        schoolName.setAlignmentX(Component.LEFT_ALIGNMENT);
    
        JLabel systemTitle = new JLabel("Library Management System");
        systemTitle.setForeground(TEXT_WHITE);
        systemTitle.setFont(new Font("Arial", Font.PLAIN, 18));
        systemTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
    
        textPanel.add(schoolName);
        textPanel.add(systemTitle);
    
        headerPanel.add(textPanel);
        
        return headerPanel;
    }
    
    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CONTENT_BG_WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel welcomeLabel = new JLabel("Welcome!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 28));
        welcomeLabel.setForeground(TEXT_BLACK);
        JLabel subLabel = new JLabel("You can now organize books and borrowers.");
        subLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subLabel.setForeground(TEXT_BLACK);
        panel.add(welcomeLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subLabel);

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(CONTENT_BG_WHITE);

        JPanel topContainer = new JPanel();
        topContainer.setBackground(CONTENT_BG_WHITE);
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        // Add Book form, visible only to admin
        JPanel addBookPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        addBookPanel.setBackground(CONTENT_BG_WHITE);
        addBookPanel.setBorder(BorderFactory.createTitledBorder("Add New Book"));
        addBookPanel.setVisible("admin".equals(currentUser.role));

        newBookIdField = new JTextField(3);
        newBookNameField = new JTextField(20);
        newBookGenreField = new JTextField(10);
        newBookSubjectField = new JTextField(10);
        newBookGradeField = new JTextField(5);
        newBookAuthorField = new JTextField(10);
        newBookCopiesField = new JTextField(3);

        JButton addBookButton = createStyledButton("Add Book");
        addBookButton.setFont(new Font("Arial", Font.BOLD, 12));
        addBookButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        addBookButton.addActionListener(e -> addBook());

        addBookPanel.add(new JLabel("ID:"));
        addBookPanel.add(newBookIdField);
        addBookPanel.add(new JLabel("Name:"));
        addBookPanel.add(newBookNameField);
        addBookPanel.add(new JLabel("Genre:"));
        addBookPanel.add(newBookGenreField);
        addBookPanel.add(new JLabel("Subject:"));
        addBookPanel.add(newBookSubjectField);
        addBookPanel.add(new JLabel("Grade:"));
        addBookPanel.add(newBookGradeField);
        addBookPanel.add(new JLabel("Author:"));
        addBookPanel.add(newBookAuthorField);
        addBookPanel.add(new JLabel("Copies:"));
        addBookPanel.add(newBookCopiesField);
        addBookPanel.add(addBookButton);
        topContainer.add(addBookPanel);
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(CONTENT_BG_WHITE);
        filterGenre = new JComboBox<>();
        filterSubject = new JComboBox<>();
        filterGrade = new JComboBox<>();
        filterName = new JTextField(20);

        filterPanel.add(new JLabel("Filter by:"));
        filterPanel.add(new JLabel("Genre:"));
        filterPanel.add(filterGenre);
        filterPanel.add(new JLabel("Subject:"));
        filterPanel.add(filterSubject);
        filterPanel.add(new JLabel("Grade:"));
        filterPanel.add(filterGrade);
        filterPanel.add(new JLabel("Name:"));
        filterPanel.add(filterName);

        ActionListener filterListener = e -> displayBooks();
        filterGenre.addActionListener(filterListener);
        filterSubject.addActionListener(filterListener);
        filterGrade.addActionListener(filterListener);
        filterName.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override
            public void update(DocumentEvent e) {
                displayBooks();
            }
        });
        topContainer.add(filterPanel);

        bookTableModel = new BookTableModel(books, currentUser.role);
        bookTable = new JTable(bookTableModel);
        styleTable(bookTable);
        
        if ("admin".equals(currentUser.role)) {
            TableColumn editColumn = bookTable.getColumnModel().getColumn(7);
            new ButtonColumn(bookTable, editColumn, "Edit", this::editBook);
        
            TableColumn removeColumn = bookTable.getColumnModel().getColumn(8);
            new ButtonColumn(bookTable, removeColumn, "Remove", this::removeBook);
        }

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.getViewport().setBackground(CONTENT_BG_WHITE);
        
        panel.add(topContainer, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBackground(CONTENT_BG_WHITE);

        transactionFormPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        transactionFormPanel.setBackground(CONTENT_BG_WHITE);
        transactionFormPanel.setBorder(BorderFactory.createTitledBorder("Add Transaction"));

        tIdNumberField = new JTextField(10);
        tBookIdField = new JTextField(5);
        tBorrowDateField = new JTextField(10);
        tDueDateField = new JTextField(10);
        tBorrowDateField.setText(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));

        JButton addButton = createStyledButton("Add Transaction");
        addButton.setFont(new Font("Arial", Font.BOLD, 12));
        addButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        addButton.addActionListener(e -> addTransaction());

        transactionFormPanel.add(new JLabel("Borrower ID:"));
        transactionFormPanel.add(tIdNumberField);
        transactionFormPanel.add(new JLabel("Book ID:"));
        transactionFormPanel.add(tBookIdField);
        transactionFormPanel.add(new JLabel("Borrowed Date:"));
        transactionFormPanel.add(tBorrowDateField);
        transactionFormPanel.add(new JLabel("Due Date:"));
        transactionFormPanel.add(tDueDateField);
        transactionFormPanel.add(addButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(CONTENT_BG_WHITE);
        JButton showBorrowed = new JButton("Borrowed Books");
        JButton showReturned = new JButton("Returned Books");
        buttonPanel.add(showBorrowed);
        buttonPanel.add(showReturned);

        JPanel topContainer = new JPanel();
        topContainer.setBackground(CONTENT_BG_WHITE);
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.add(transactionFormPanel);
        topContainer.add(buttonPanel);

        transactionTablesLayout = new CardLayout();
        transactionTablesPanel = new JPanel(transactionTablesLayout);
        transactionTablesPanel.setBackground(CONTENT_BG_WHITE);

        borrowedTableModel = new BorrowedTableModel(new ArrayList<>(), currentUser.role);
        borrowedTable = new JTable(borrowedTableModel);
        styleTable(borrowedTable);
        
        if ("admin".equals(currentUser.role)) {
            TableColumn editColumn = borrowedTable.getColumnModel().getColumn(5);
            new ButtonColumn(borrowedTable, editColumn, "Edit", this::editTransaction);
        }
        
        TableColumn returnColumn = borrowedTable.getColumnModel().getColumn(borrowedTable.getColumnCount() - 1);
        new ButtonColumn(borrowedTable, returnColumn, "Return", this::returnBook);

        transactionTablesPanel.add(new JScrollPane(borrowedTable), "borrowed");

        returnedTableModel = new ReturnedTableModel(new ArrayList<>());
        returnedTable = new JTable(returnedTableModel);
        styleTable(returnedTable);
        transactionTablesPanel.add(new JScrollPane(returnedTable), "returned");

        ActionListener tableSwitcher = e -> {
            String command = e.getActionCommand();
            if(command.contains("Borrowed")){
                showTransactionTable("borrowed");
            } else {
                showTransactionTable("returned");
            }
        };
        showBorrowed.addActionListener(tableSwitcher);
        showReturned.addActionListener(tableSwitcher);

        panel.add(topContainer, BorderLayout.NORTH);
        panel.add(transactionTablesPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG_WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Overdue Reports"));

        reportTableModel = new ReportTableModel(new ArrayList<>());
        JTable reportTable = new JTable(reportTableModel);
        styleTable(reportTable);
        
        TableColumn penaltyColumn = reportTable.getColumnModel().getColumn(6);
        penaltyColumn.setCellRenderer(new PenaltyCellRenderer());

        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);
        return panel;
    }

    private int calculatePenalty(LocalDate dueDate) {
        LocalDate today = LocalDate.now();
        if (today.isAfter(dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(dueDate, today);
            return (int) (daysLate * PENALTY_PER_DAY);
        }
        return 0;
    }

    private void login() {
        String id = staffIdField.getText();
        String pass = new String(passwordField.getPassword());

        currentUser = users.stream()
                .filter(u -> u.id.equals(id) && u.password.equals(pass))
                .findFirst()
                .orElse(null);

        if (currentUser != null) {
            createDashboard();
            mainContainer.add(dashboard, "DASHBOARD");
            mainCardLayout.show(mainContainer, "DASHBOARD");
            loggedInAsLabel.setText("Logged in as: " + currentUser.role);
            contentCardLayout.show(mainContentPanel, "welcome");
            renderInbox();

            if ("admin".equals(currentUser.role)) {
                Timer timer = new Timer(2000, e -> {
                    receiveNewBookEmail(new InboxMessage(
                        "Artificial Intelligence Basics", "Technology", "AI",
                        "Grade11",  "Dr. Robles", 10
                    ));
                });
                timer.setRepeats(false);
                timer.start();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid ID or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        currentUser = null;
        mainCardLayout.show(mainContainer, "LOGIN");
        staffIdField.setText("Enter ID Number");
        staffIdField.setForeground(Color.GRAY);
        passwordField.setText("Enter Password");
        passwordField.setForeground(Color.GRAY);
    }

    private void showPage(String page) {
        contentCardLayout.show(mainContentPanel, page);
        if ("inventory".equals(page)) {
            populateDropdowns();
            displayBooks();
        } else if ("transactions".equals(page)) {
            showTransactionTable("borrowed");
        } else if ("reports".equals(page)) {
            displayReports();
        }
    }

    private void populateDropdowns() {
        populateComboBox(filterGenre, books.stream().map(b -> b.genre));
        populateComboBox(filterSubject, books.stream().map(b -> b.subject));
        populateComboBox(filterGrade, books.stream().map(b -> b.grade));
    }

    private void populateComboBox(JComboBox<String> comboBox, Stream<String> dataStream) {
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) comboBox.getModel();
        Object selected = model.getSelectedItem();
        model.removeAllElements();
        model.addElement("All");
        dataStream.distinct().sorted().forEach(model::addElement);
        model.setSelectedItem(selected);
        if(comboBox.getSelectedIndex() == -1) comboBox.setSelectedIndex(0);
    }
    

    private void addBook() {
        try {
            int id = Integer.parseInt(newBookIdField.getText());
            String name = newBookNameField.getText();
            String genre = newBookGenreField.getText();
            String subject = newBookSubjectField.getText();
            String grade = newBookGradeField.getText();
            String author = newBookAuthorField.getText();
            int copies = Integer.parseInt(newBookCopiesField.getText());

            if (name.isBlank() || genre.isBlank() || subject.isBlank() || grade.isBlank() || author.isBlank()) {
                JOptionPane.showMessageDialog(this, "All fields must be filled.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (books.stream().anyMatch(b -> b.id == id)) {
                JOptionPane.showMessageDialog(this, "A book with this ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            books.add(new Book(id, name, genre, subject, grade, author, copies));
            JOptionPane.showMessageDialog(this, "Book added successfully!");
            
            newBookIdField.setText("");
            newBookNameField.setText("");
            newBookGenreField.setText("");
            newBookSubjectField.setText("");
            newBookGradeField.setText("");
            newBookAuthorField.setText("");
            newBookCopiesField.setText("");
            
            populateDropdowns();
            displayBooks();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID and Copies must be numbers.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeBook(int bookIndex) {
        Book bookToRemove = books.get(bookIndex);
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to remove \"" + bookToRemove.name + "\"?",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (choice == JOptionPane.YES_OPTION) {
            books.remove(bookIndex);
            bookTableModel.fireTableRowsDeleted(bookIndex, bookIndex);
            JOptionPane.showMessageDialog(this, "Book removed successfully!");
        }
    }

    private void displayBooks() {
        String genre = (String) filterGenre.getSelectedItem();
        String subject = (String) filterSubject.getSelectedItem();
        String grade = (String) filterGrade.getSelectedItem();
        String name = filterName.getText().toLowerCase();

        List<Book> filteredBooks = books.stream()
            .filter(b -> (genre == null || "All".equals(genre) || b.genre.equals(genre)))
            .filter(b -> (subject == null || "All".equals(subject) || b.subject.equals(subject)))
            .filter(b -> (grade == null || "All".equals(grade) || b.grade.equals(grade)))
            .filter(b -> (name.isEmpty() || b.name.toLowerCase().contains(name)))
            .collect(Collectors.toList());

        bookTableModel.setBooks(filteredBooks);
    }

    private void editBook(int bookIndex) {
        Book bookToEdit = books.get(bookIndex);
        EditBookDialog dialog = new EditBookDialog(this, bookToEdit);
        dialog.setVisible(true);
        if (dialog.isBookUpdated()) {
            bookTableModel.fireTableRowsUpdated(bookIndex, bookIndex);
            populateDropdowns(); 
            displayBooks(); 
            JOptionPane.showMessageDialog(this, "Book updated successfully!");
        }
    }
    

    private void editTransaction(int transactionIndex) {
        Transaction transactionToEdit = transactions.get(transactionIndex);
        EditTransactionDialog dialog = new EditTransactionDialog(this, transactionToEdit);
        dialog.setVisible(true);
        if (dialog.isTransactionUpdated()) {
            borrowedTableModel.fireTableRowsUpdated(transactionIndex, transactionIndex);
            JOptionPane.showMessageDialog(this, "Transaction updated successfully!");
        }
    }

    private void addTransaction() {
        try {
            String idNumber = tIdNumberField.getText();
            int bookID = Integer.parseInt(tBookIdField.getText());
            LocalDate borrowDate = LocalDate.parse(tBorrowDateField.getText());
            LocalDate dueDate = LocalDate.parse(tDueDateField.getText());

            if (idNumber.isBlank() || tBookIdField.getText().isBlank()) {
                throw new Exception("Fields cannot be empty.");
            }

            Book book = books.stream().filter(b -> b.id == bookID).findFirst().orElse(null);

            if (book != null && book.copies > 0) {
                transactions.add(new Transaction(idNumber, bookID, borrowDate, dueDate, currentUser.id));
                book.copies--;
                JOptionPane.showMessageDialog(this, "Transaction added!");
                showTransactionTable("borrowed");
                tIdNumberField.setText("");
                tBookIdField.setText("");
                tDueDateField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Book not available!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid input: Please check all fields.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void showTransactionTable(String type) {
        if ("borrowed".equals(type)) {
            borrowedTableModel.setTransactions(transactions);
            transactionTablesLayout.show(transactionTablesPanel, "borrowed");
        } else {
            returnedTableModel.setReturnedBooks(returnedBooks);
            transactionTablesLayout.show(transactionTablesPanel, "returned");
        }
    }

    private void returnBook(int transactionIndex) {
        Transaction t = transactions.get(transactionIndex);
        Book book = books.stream().filter(b -> b.id == t.bookID).findFirst().orElse(null);
        if (book != null) book.copies++;

        LocalDate returnDate = LocalDate.now();
        returnedBooks.add(new ReturnedBook(t.idNumber, t.bookID, returnDate, currentUser.id));

        if (returnDate.isAfter(t.dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(t.dueDate, returnDate);
            overdueReports.add(new OverdueReport(
                t.idNumber, t.bookID, t.borrowDate, t.dueDate,
                returnDate.format(DateTimeFormatter.ISO_LOCAL_DATE), daysLate
            ));
        }
        transactions.remove(transactionIndex);
        showTransactionTable("borrowed");
        JOptionPane.showMessageDialog(this, "Book returned successfully!");
    }

    private void displayReports() {
        List<OverdueReport> currentReports = new ArrayList<>();
        LocalDate today = LocalDate.now();

        transactions.forEach(t -> {
            if (today.isAfter(t.dueDate)) {
                long daysLate = ChronoUnit.DAYS.between(t.dueDate, today);
                currentReports.add(new OverdueReport(
                    t.idNumber, t.bookID, t.borrowDate, t.dueDate, "Not Returned", daysLate
                ));
            }
        });

        currentReports.addAll(overdueReports);
        currentReports.sort(Comparator.comparing(r -> r.dueDate));

        reportTableModel.setReports(currentReports);
    }


    private void receiveNewBookEmail(InboxMessage msg) {
        inbox.add(msg);
        renderInbox();
    }

    private void renderInbox() {
        inboxPanel.removeAll();
        if (inbox.isEmpty()) {
            JLabel noMsgLabel = new JLabel("<html><p style='color:white;text-align:center;'>No new messages</p></html>");
            noMsgLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            inboxPanel.add(noMsgLabel);
        } else {
            inbox.forEach(this::createInboxMessageUI);
        }
        inboxPanel.revalidate();
        inboxPanel.repaint();
    }

    private void createInboxMessageUI(InboxMessage msg) {
        JPanel msgPanel = new JPanel();
        msgPanel.setLayout(new BoxLayout(msgPanel, BoxLayout.Y_AXIS));
        msgPanel.setBackground(CONTENT_BG_WHITE);
        msgPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MSG_BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        msgPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel("📩 New Book Arrived!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        msgPanel.add(titleLabel);
        msgPanel.add(Box.createVerticalStrut(5));
        msgPanel.add(createMsgLabel("Title: " + msg.name));
        msgPanel.add(createMsgLabel("Author: " + msg.author));
        msgPanel.add(createMsgLabel("Quantity: " + msg.copies));
        msgPanel.add(Box.createVerticalStrut(8));

        JButton addButton = createStyledButton("➕ Add to Inventory");
        addButton.setFont(new Font("Arial", Font.BOLD, 12));
        addButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        addButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        addButton.addActionListener(e -> addBookFromEmail(msg));
        msgPanel.add(addButton);

        inboxPanel.add(msgPanel);
        inboxPanel.add(Box.createVerticalStrut(10));
    }

    private JLabel createMsgLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }


    private void addBookFromEmail(InboxMessage msg) {
        int newId = books.stream().mapToInt(b -> b.id).max().orElse(0) + 1;
        Book newBook = new Book(newId, msg.name, msg.genre, msg.subject, msg.grade, msg.author, msg.copies);
        books.add(newBook);
        inbox.remove(msg);

        JOptionPane.showMessageDialog(this, "\"" + msg.name + "\" has been added to inventory!");

        renderInbox();
        if (bookTable != null && bookTable.isShowing()) {
            populateDropdowns();
            displayBooks();
        }
    }


    private void styleTextField(JTextField field, String placeholder) {
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        field.setText(placeholder);
        field.setForeground(Color.GRAY);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BTN_SKY);
        button.setForeground(TEXT_WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) { button.setBackground(BTN_SKY_HOVER); }
            public void mouseExited(MouseEvent evt) { button.setBackground(BTN_SKY); }
        });
        return button;
    }

    private JButton createSidebarButton(String text) {
        JButton button = createStyledButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        return button;
    }

    private JLabel createSidebarLabel(String text, int style, int size) {
        JLabel label = new JLabel(text);
        label.setBackground(SIDEBAR_NAVY);
        label.setForeground(TEXT_WHITE);
        label.setFont(new Font("Arial", style, size));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void styleTable(JTable table) {
        table.getTableHeader().setBackground(BG_NAVY);
        table.getTableHeader().setForeground(TEXT_WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setFillsViewportHeight(true);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setSelectionBackground(BTN_SKY);
        table.setSelectionForeground(TEXT_WHITE);

        ((DefaultTableCellRenderer)table.getTableHeader().getDefaultRenderer())
            .setHorizontalAlignment(JLabel.CENTER);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (!table.getColumnName(i).equals("Action") && !table.getColumnName(i).equals("Edit") && !table.getColumnName(i).equals("Return") && !table.getColumnName(i).equals("Remove")) { 
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }

    private static abstract class SimpleDocumentListener implements DocumentListener {
        public void insertUpdate(DocumentEvent e) { update(e); }
        public void removeUpdate(DocumentEvent e) { update(e); }
        public void changedUpdate(DocumentEvent e) { update(e); }
        public abstract void update(DocumentEvent e);
    }
    

    class ButtonColumn extends AbstractCellEditor implements TableCellRenderer, ActionListener, TableCellEditor {
        private final JTable table;
        private final JButton renderButton;
        private final JButton editButton;
        private final String buttonText;
        private final IntConsumer action;

        public ButtonColumn(JTable table, TableColumn column, String buttonText, IntConsumer action) {
            this.table = table;
            this.buttonText = buttonText;
            this.action = action;
            this.renderButton = new JButton(buttonText);
            this.editButton = new JButton(buttonText);
            
            this.renderButton.setOpaque(true);
            this.editButton.setOpaque(true);
            this.editButton.addActionListener(this);
            
            column.setCellRenderer(this);
            column.setCellEditor(this);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            this.renderButton.setBackground(BTN_SKY);
            this.renderButton.setForeground(TEXT_WHITE);
            return this.renderButton;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.editButton.setBackground(BTN_SKY);
            this.editButton.setForeground(TEXT_WHITE);
            return this.editButton;
        }

        @Override
        public Object getCellEditorValue() {
            return this.buttonText;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            SwingUtilities.invokeLater(() -> {
                int modelRow = table.convertRowIndexToModel(table.getEditingRow());
                fireEditingStopped();
                action.accept(modelRow);
            });
        }
    }


     // ABSTRACTION & INHERITANCE
    
    
    private class BookTableModel extends AbstractTableModel {
        private String[] columns;
        private List<Book> books;
        public BookTableModel(List<Book> books, String role) { 
            this.books = books; 
            if ("admin".equals(role)) {
                this.columns = new String[]{"ID", "Name", "Genre", "Subject", "Grade", "Author", "Copies", "Edit", "Remove"};
            } else {
                this.columns = new String[]{"ID", "Name", "Genre", "Subject", "Grade", "Author", "Copies"};
            }
        }
        public void setBooks(List<Book> books) { this.books = books; fireTableDataChanged(); }
        @Override public int getRowCount() { return books.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }
        @Override public boolean isCellEditable(int row, int col) {
            String columnName = getColumnName(col);
            return "Edit".equals(columnName) || "Remove".equals(columnName);
        }
        @Override public Object getValueAt(int row, int col) {
            Book b = books.get(row);
            String columnName = getColumnName(col);
            switch (columnName) {
                case "ID": return b.id;
                case "Name": return b.name;
                case "Genre": return b.genre;
                case "Subject": return b.subject;
                case "Grade": return b.grade;
                case "Author": return b.author;
                case "Copies": return b.copies;
                case "Edit": return "Edit";
                case "Remove": return "Remove";
                default: return null;
            }
        }
    }

        private class BorrowedTableModel extends AbstractTableModel {
        private String[] columns;
        private List<Transaction> transactions;
        public BorrowedTableModel(List<Transaction> transactions, String role) { 
            this.transactions = transactions; 
            if ("admin".equals(role)) {
                this.columns = new String[]{"Borrower ID", "Book ID", "Borrowed Date", "Due Date", "Staff ID", "Edit", "Return"};
            } else {
                this.columns = new String[]{"Borrower ID", "Book ID", "Borrowed Date", "Due Date", "Staff ID", "Return"};
            }
        }
            public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; fireTableDataChanged(); }
        @Override public int getRowCount() { return transactions.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }
        @Override public boolean isCellEditable(int row, int col) {
            String columnName = getColumnName(col);
            return "Edit".equals(columnName) || "Return".equals(columnName);
        }
        @Override public Object getValueAt(int row, int col) {
            Transaction t = transactions.get(row);
            String columnName = getColumnName(col);
            switch (columnName) {
                case "Borrower ID": return t.idNumber;
                case "Book ID": return t.bookID;
                case "Borrowed Date": return t.borrowDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
                case "Due Date": return t.dueDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
                case "Staff ID": return t.staffID;
                case "Edit": return "Edit";
                case "Return": return "Return";
                default: return null;
            }
        }
    }

    private static class ReturnedTableModel extends AbstractTableModel {
        private final String[] columns = {"Borrower ID", "Book ID", "Return Date", "Staff ID"};
        private List<ReturnedBook> returnedBooks;
        public ReturnedTableModel(List<ReturnedBook> books) { this.returnedBooks = books; }
        public void setReturnedBooks(List<ReturnedBook> books) { this.returnedBooks = books; fireTableDataChanged(); }
        @Override public int getRowCount() { return returnedBooks.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }
        @Override public Object getValueAt(int row, int col) {
            ReturnedBook rb = returnedBooks.get(row);
            switch (col) {
                case 0: return rb.idNumber;
                case 1: return rb.bookID;
                case 2: return rb.returnDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
                case 3: return rb.staffID;
                default: return null;
            }
        }
    }

    private static class ReportTableModel extends AbstractTableModel {
        private final String[] columns = {"Borrower ID", "Book ID", "Borrowed Date", "Due Date", "Returned Date", "Days Late", "Penalty"};
        private List<OverdueReport> reports;
        public ReportTableModel(List<OverdueReport> reports) { this.reports = reports; }
        public void setReports(List<OverdueReport> reports) { this.reports = reports; fireTableDataChanged(); }
        @Override public int getRowCount() { return reports.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }
        @Override public Object getValueAt(int row, int col) {
            OverdueReport r = reports.get(row);
            switch (col) {
                case 0: return r.idNumber;
                case 1: return r.bookID;
                case 2: return r.borrowDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
                case 3: return r.dueDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
                case 4: return r.returnDate;
                case 5: return r.daysLate;
                case 6: 
                    LocalDate dueDate = r.dueDate;
                    LocalDate today = LocalDate.now();
                    if (r.returnDate != null && !r.returnDate.equals("Not Returned")) {
                        today = LocalDate.parse(r.returnDate);
                    }
                    if (today.isAfter(dueDate)) {
                        long daysLate = ChronoUnit.DAYS.between(dueDate, today);
                        return (int) (daysLate * PENALTY_PER_DAY);
                    }
                    return 0;
                default: return null;
            }
        }
        @Override
        public Class getColumnClass(int c) {
            return getValueAt(0, c).getClass();
        }
    }
    
    private class PenaltyCellRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (value instanceof Integer) {
                int penalty = (Integer) value;
                if (penalty > 0) {
                    c.setForeground(Color.RED);
                    setHorizontalAlignment(JLabel.RIGHT);
                    setText(String.format("₱ %d.00", penalty));
                } else {
                    c.setForeground(TEXT_BLACK);
                    setHorizontalAlignment(JLabel.RIGHT);
                    setText("₱ 0.00");
                }
            }
            return c;
        }
    }
    
    private class EditBookDialog extends JDialog {
        private Book book;
        private boolean updated = false;
        
        private JTextField nameField, genreField, subjectField, gradeField, authorField, copiesField;
        
        public EditBookDialog(JFrame parent, Book book) {
            super(parent, "Edit Book: " + book.name, true); 
            this.book = book;
            
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(CONTENT_BG_WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            
            JLabel idLabel = new JLabel("ID:");
            JLabel nameLabel = new JLabel("Name:");
            JLabel genreLabel = new JLabel("Genre:");
            JLabel subjectLabel = new JLabel("Subject:");
            JLabel gradeLabel = new JLabel("Grade:");
            JLabel authorLabel = new JLabel("Author:");
            JLabel copiesLabel = new JLabel("Copies:");
            
            JLabel idValueLabel = new JLabel(String.valueOf(book.id));
            nameField = new JTextField(book.name, 20);
            genreField = new JTextField(book.genre, 20);
            subjectField = new JTextField(book.subject, 20);
            gradeField = new JTextField(book.grade, 20);
            authorField = new JTextField(book.author, 20);
            copiesField = new JTextField(String.valueOf(book.copies), 20);
            
            int row = 0;
            
            gbc.gridx = 0; gbc.gridy = row; panel.add(idLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(idValueLabel, gbc);

            gbc.gridx = 0; gbc.gridy = row; panel.add(nameLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(nameField, gbc);

            gbc.gridx = 0; gbc.gridy = row; panel.add(genreLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(genreField, gbc);

            gbc.gridx = 0; gbc.gridy = row; panel.add(subjectLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(subjectField, gbc);

            gbc.gridx = 0; gbc.gridy = row; panel.add(gradeLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(gradeField, gbc);

            gbc.gridx = 0; gbc.gridy = row; panel.add(authorLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(authorField, gbc);
            
            gbc.gridx = 0; gbc.gridy = row; panel.add(copiesLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(copiesField, gbc);
            
            JButton saveButton = createStyledButton("Save Changes");
            saveButton.addActionListener(e -> saveChanges());
            
            JButton cancelButton = new JButton("Cancel");
            cancelButton.addActionListener(e -> dispose());
            
            JPanel buttonPanel = new JPanel();
            buttonPanel.setBackground(CONTENT_BG_WHITE);
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            
            gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; panel.add(buttonPanel, gbc);
            
            add(panel);
            pack();
            setLocationRelativeTo(parent);
        }
        
        private void saveChanges() {
            try {
                book.name = nameField.getText();
                book.genre = genreField.getText();
                book.subject = subjectField.getText();
                book.grade = gradeField.getText();
                book.author = authorField.getText();
                book.copies = Integer.parseInt(copiesField.getText());
                
                updated = true;
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Copies must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        public boolean isBookUpdated() {
            return updated;
        }
    }
    

    private class EditTransactionDialog extends JDialog {
        private Transaction transaction;
        private boolean updated = false;

        private JTextField idNumberField;
        private JTextField bookIdField;
        private JTextField borrowDateField;
        private JTextField dueDateField;

        public EditTransactionDialog(JFrame parent, Transaction transaction) {
            super(parent, "Edit Transaction", true);
            this.transaction = transaction;

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(CONTENT_BG_WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JLabel idNumberLabel = new JLabel("Borrower ID:");
            JLabel bookIdLabel = new JLabel("Book ID:");
            JLabel borrowDateLabel = new JLabel("Borrowed Date:");
            JLabel dueDateLabel = new JLabel("Due Date:");

            idNumberField = new JTextField(transaction.idNumber, 15);
            bookIdField = new JTextField(String.valueOf(transaction.bookID), 15);
            borrowDateField = new JTextField(transaction.borrowDate.format(DateTimeFormatter.ISO_LOCAL_DATE), 15);
            dueDateField = new JTextField(transaction.dueDate.format(DateTimeFormatter.ISO_LOCAL_DATE), 15);

            int row = 0;

            gbc.gridx = 0; gbc.gridy = row; panel.add(idNumberLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(idNumberField, gbc);

            gbc.gridx = 0; gbc.gridy = row; panel.add(bookIdLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(bookIdField, gbc);

            gbc.gridx = 0; gbc.gridy = row; panel.add(borrowDateLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(borrowDateField, gbc);

            gbc.gridx = 0; gbc.gridy = row; panel.add(dueDateLabel, gbc);
            gbc.gridx = 1; gbc.gridy = row++; panel.add(dueDateField, gbc);

            JButton saveButton = createStyledButton("Save Changes");
            saveButton.addActionListener(e -> saveChanges());

            JButton cancelButton = new JButton("Cancel");
            cancelButton.addActionListener(e -> dispose());

            JPanel buttonPanel = new JPanel();
            buttonPanel.setBackground(CONTENT_BG_WHITE);
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; panel.add(buttonPanel, gbc);

            add(panel);
            pack();
            setLocationRelativeTo(parent);
        }

        private void saveChanges() {
            try {
                transaction.idNumber = idNumberField.getText();
                transaction.bookID = Integer.parseInt(bookIdField.getText());
                transaction.borrowDate = LocalDate.parse(borrowDateField.getText());
                transaction.dueDate = LocalDate.parse(dueDateField.getText());

                updated = true;
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: Please check all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        public boolean isTransactionUpdated() {
            return updated;
        }
    }
    

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LibraryManagementSystem().setVisible(true);
        });
    }
}   
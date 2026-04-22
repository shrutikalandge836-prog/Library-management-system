package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * Admin Dashboard — Smart Library CMS
 * ─────────────────────────────────────────────────────────────
 *  TAB 1 — Books Management
 *    ✅ Add new book
 *    ✅ Update book details
 *    ✅ Delete book
 *    ✅ Search books by title / author / genre
 *    ✅ View all books with availability
 *
 *  TAB 2 — Members Management
 *    ✅ Add member
 *    ✅ Update member
 *    ✅ Delete member
 *    ✅ View all members
 *
 *  TAB 3 — Borrow Records
 *    ✅ View ALL borrow records
 *    ✅ Mark book as Returned (auto updates book availability)
 *    ✅ Filter by status (Borrowed / Returned / Overdue)
 *    ✅ Live stats: Total / Borrowed / Returned counts
 * ─────────────────────────────────────────────────────────────
 */
public class AdminDashboard extends JFrame {

    private final String adminName;

    // ── Books tab ─────────────────────────────────────────────────────────────
    private JTable            bookTable;
    private DefaultTableModel bookModel;
    private JTextField        bTitle, bAuthor, bGenre, bCopies, bSearch;

    // ── Members tab ───────────────────────────────────────────────────────────
    private JTable            memTable;
    private DefaultTableModel memModel;
    private JTextField        mName, mEmail, mPhone, mAddress;

    // ── Borrow tab ────────────────────────────────────────────────────────────
    private JTable            borTable;
    private DefaultTableModel borModel;
    private JComboBox<String> borFilter;
    private JLabel            lbBorTotal, lbBorActive, lbBorReturned;

    // ── palette (deep burgundy + cream) ──────────────────────────────────────
    private static final Color C_BG      = new Color(12,   6,   2);
    private static final Color C_PANEL   = new Color(28,  14,   5);
    private static final Color C_TABS    = new Color(40,  20,   8);
    private static final Color C_HDR     = new Color(90,  35,  10);
    private static final Color C_GREEN   = new Color(34, 197,  94);
    private static final Color C_BLUE    = new Color(59, 130, 246);
    private static final Color C_RED     = new Color(220, 53,  53);
    private static final Color C_AMBER   = new Color(251,191,  36);
    private static final Color C_BROWN   = new Color(139, 69,  19);
    private static final Color C_SLATE   = new Color(100, 70,  40);
    private static final Color C_TXT     = new Color(255,240, 210);
    private static final Color C_DIM     = new Color(185,145,  90);
    private static final Color C_IN_BG   = new Color( 40, 20,   8);
    private static final Color C_IN_BDR  = new Color( 90, 55,  20);
    private static final Color C_ROW_A   = new Color( 18,  9,   3);
    private static final Color C_ROW_B   = new Color( 26, 13,   4);
    private static final Color C_SEL     = new Color( 90, 40,  10);
    private static final Color C_TBL_FG  = new Color(240,215, 175);

    public AdminDashboard(String adminName) {
        this.adminName = adminName;
        setTitle("Admin Dashboard  ·  Library CMS");
        setSize(1250, 760);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 650));
        getContentPane().setBackground(C_BG);

        buildUI();
        loadBooks();
        loadMembers();
        loadBorrowRecords(null);
        setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(C_TABS);
        tabs.setForeground(C_TXT);
        tabs.setFont(new Font("Segoe UI",Font.BOLD,13));
        tabs.setBackground(C_BG);

        tabs.addTab("📚  Books",          buildBooksTab());
        tabs.addTab("👥  Members",        buildMembersTab());
        tabs.addTab("📋  Borrow Records", buildBorrowTab());

        // style tabs
        tabs.setBorder(new EmptyBorder(6,6,6,6));
        add(tabs, BorderLayout.CENTER);
    }

    // ── TOP BAR ──────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_PANEL);
        p.setBorder(new EmptyBorder(12,22,12,22));

        JLabel lTitle = new JLabel("📚  Smart Library CMS  —  Admin Portal");
        lTitle.setFont(new Font("Georgia",Font.BOLD,17));
        lTitle.setForeground(C_TXT);
        p.add(lTitle, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        right.setOpaque(false);
        JLabel lUser = new JLabel("🔑  " + adminName);
        lUser.setFont(new Font("Segoe UI",Font.PLAIN,12));
        lUser.setForeground(C_DIM);
        right.add(lUser);
        right.add(mkBtn("Logout", C_RED, e -> { dispose(); new Login(); }));
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TAB 1 — BOOKS
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildBooksTab() {
        JPanel p = new JPanel(new BorderLayout(0,0));
        p.setBackground(C_BG);

        // ── left form ─────────────────────────────────────────────────────────
        JPanel left = formPanel();
        heading(left,"📖  Book Details"); gap(left,14);

        fieldLbl(left,"Title");          gap(left,4);
        bTitle   = tf(left);             gap(left,10);
        fieldLbl(left,"Author");         gap(left,4);
        bAuthor  = tf(left);             gap(left,10);
        fieldLbl(left,"Genre");          gap(left,4);
        bGenre   = tf(left);             gap(left,10);
        fieldLbl(left,"Total Copies");   gap(left,4);
        bCopies  = tf(left);             gap(left,20);

        JButton btnAdd = mkBtn("➕  Add Book",    C_GREEN, e -> addBook());
        JButton btnUpd = mkBtn("✏️  Update Book", C_BLUE,  e -> updateBook());
        JButton btnDel = mkBtn("🗑️  Delete Book", C_RED,   e -> deleteBook());
        JButton btnClr = mkBtn("✖  Clear",        C_SLATE, e -> clearBookForm());
        for (JButton b : new JButton[]{btnAdd,btnUpd,btnDel,btnClr}) {
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
            b.setAlignmentX(LEFT_ALIGNMENT);
            left.add(b); gap(left,7);
        }
        left.add(Box.createVerticalGlue());

        // search area
        divider(left); gap(left,10);
        fieldLbl(left,"Search by Title / Author / Genre"); gap(left,5);
        bSearch = tf(left); gap(left,8);
        JButton btnSrch = mkBtn("🔍  Search", C_BROWN, e -> searchBooks());
        btnSrch.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        btnSrch.setAlignmentX(LEFT_ALIGNMENT);
        left.add(btnSrch); gap(left,6);
        JButton btnAll = mkBtn("↩  Show All", C_SLATE, e -> loadBooks());
        btnAll.setMaximumSize(new Dimension(Integer.MAX_VALUE,36));
        btnAll.setAlignmentX(LEFT_ALIGNMENT);
        left.add(btnAll);

        // ── table ──────────────────────────────────────────────────────────────
        String[] cols = {"ID","Title","Author","Genre","Total","Available","Added Date"};
        bookModel = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        bookTable = mkTable(bookModel, new int[]{42,220,150,100,55,75,160});
        bookTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillBookForm();
        });

        // colour available column
        bookTable = new JTable(bookModel){
            public Component prepareRenderer(TableCellRenderer r, int row, int col){
                Component c=super.prepareRenderer(r,row,col);
                applyRowStyle(c,this,row);
                if (col==5 && !isRowSelected(row)){
                    try {
                        int av=Integer.parseInt(getValueAt(row,col).toString());
                        c.setForeground(av>0?C_GREEN:C_RED);
                    } catch (Exception ignored){}
                }
                return c;
            }
        };
        styleJTable(bookTable, new int[]{42,220,150,100,55,75,160});
        bookTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillBookForm();
        });

        JPanel center = tablePanel("All Books", bookTable,
            mkBtn("🔄 Refresh",C_SLATE,e->loadBooks()));
        p.add(left,BorderLayout.WEST);
        p.add(center,BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TAB 2 — MEMBERS
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildMembersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);

        JPanel left = formPanel();
        heading(left,"👤  Member Details"); gap(left,14);

        fieldLbl(left,"Full Name");  gap(left,4); mName    = tf(left); gap(left,10);
        fieldLbl(left,"Email");      gap(left,4); mEmail   = tf(left); gap(left,10);
        fieldLbl(left,"Phone");      gap(left,4); mPhone   = tf(left); gap(left,10);
        fieldLbl(left,"Address");    gap(left,4); mAddress = tf(left); gap(left,20);

        JButton btnAdd = mkBtn("➕  Add Member",    C_GREEN, e -> addMember());
        JButton btnUpd = mkBtn("✏️  Update Member", C_BLUE,  e -> updateMember());
        JButton btnDel = mkBtn("🗑️  Delete Member", C_RED,   e -> deleteMember());
        JButton btnClr = mkBtn("✖  Clear",          C_SLATE, e -> clearMemForm());
        for (JButton b : new JButton[]{btnAdd,btnUpd,btnDel,btnClr}) {
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
            b.setAlignmentX(LEFT_ALIGNMENT);
            left.add(b); gap(left,7);
        }
        left.add(Box.createVerticalGlue());

        String[] cols = {"ID","Name","Email","Phone","Address","Joined"};
        memModel = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        memTable = new JTable(memModel){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col); applyRowStyle(c,this,row); return c;
            }
        };
        styleJTable(memTable, new int[]{42,160,180,100,180,160});
        memTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillMemForm();
        });

        JPanel center = tablePanel("All Members", memTable,
            mkBtn("🔄 Refresh",C_SLATE,e->loadMembers()));
        p.add(left,BorderLayout.WEST);
        p.add(center,BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TAB 3 — BORROW RECORDS
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildBorrowTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);

        // ── left controls ─────────────────────────────────────────────────────
        JPanel left = formPanel();
        heading(left,"📊  Statistics"); gap(left,10);

        JPanel statGrid = new JPanel(new GridLayout(1,3,6,0));
        statGrid.setOpaque(false);
        statGrid.setAlignmentX(LEFT_ALIGNMENT);
        statGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE,60));
        lbBorTotal    = statCard("—","Total",   C_BLUE);
        lbBorActive   = statCard("—","Borrowed",C_AMBER);
        lbBorReturned = statCard("—","Returned",C_GREEN);
        statGrid.add(lbBorTotal); statGrid.add(lbBorActive); statGrid.add(lbBorReturned);
        left.add(statGrid); gap(left,18); divider(left); gap(left,14);

        heading(left,"⚙️  Filter Records"); gap(left,8);
        fieldLbl(left,"Status filter:"); gap(left,5);
        borFilter = new JComboBox<>(new String[]{"All","Borrowed","Returned","Overdue"});
        styleCombo(borFilter);
        left.add(borFilter); gap(left,8);

        JButton btnFilter = mkBtn("Apply Filter", C_BROWN, e -> {
            String sel=(String)borFilter.getSelectedItem();
            loadBorrowRecords("All".equals(sel)?null:sel);
        });
        btnFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        btnFilter.setAlignmentX(LEFT_ALIGNMENT);
        left.add(btnFilter); gap(left,18); divider(left); gap(left,14);

        heading(left,"✅  Mark as Returned"); gap(left,6);
        JLabel hint = new JLabel("<html>① Click a Borrowed row<br>② Click Mark Returned below</html>");
        hint.setFont(new Font("Segoe UI",Font.PLAIN,11));
        hint.setForeground(C_DIM);
        hint.setAlignmentX(LEFT_ALIGNMENT);
        left.add(hint); gap(left,8);

        JButton btnReturn = mkBtn("📥  Mark as Returned", C_GREEN, e -> markReturned());
        btnReturn.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        btnReturn.setAlignmentX(LEFT_ALIGNMENT);
        left.add(btnReturn); gap(left,8);

        JButton btnRefresh = mkBtn("🔄  Refresh All", C_SLATE, e -> {
            borFilter.setSelectedIndex(0); loadBorrowRecords(null);
        });
        btnRefresh.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        btnRefresh.setAlignmentX(LEFT_ALIGNMENT);
        left.add(btnRefresh);
        left.add(Box.createVerticalGlue());

        JLabel note = new JLabel("<html><i>Returning a book auto-restores availability.</i></html>");
        note.setFont(new Font("Segoe UI",Font.PLAIN,11));
        note.setForeground(C_DIM);
        note.setAlignmentX(LEFT_ALIGNMENT);
        left.add(note);

        // ── borrow table ──────────────────────────────────────────────────────
        String[] cols = {"Rec.ID","Member","Book Title","Borrow Date","Due Date","Return Date","Status"};
        borModel = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        borTable = new JTable(borModel){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col);
                if (isRowSelected(row)){c.setBackground(C_SEL);c.setForeground(Color.WHITE);}
                else {
                    c.setBackground(row%2==0?C_ROW_A:C_ROW_B);
                    if (col==6 && !isRowSelected(row)){
                        String v=(String)getValueAt(row,col);
                        if ("Returned".equalsIgnoreCase(v)) c.setForeground(C_GREEN);
                        else if ("Overdue".equalsIgnoreCase(v)) c.setForeground(C_RED);
                        else c.setForeground(C_AMBER);
                    } else { c.setForeground(C_TBL_FG); }
                }
                return c;
            }
        };
        styleJTable(borTable, new int[]{55,140,200,150,150,150,95});

        JPanel center = tablePanel("All Borrow Records", borTable,
            mkBtn("🔄 Refresh",C_SLATE,e->loadBorrowRecords(null)));
        p.add(left,BorderLayout.WEST);
        p.add(center,BorderLayout.CENTER);
        return p;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  DB — BOOKS
    // ─────────────────────────────────────────────────────────────────────────
    private void addBook() {
        String title  = bTitle.getText().trim();
        String author = bAuthor.getText().trim();
        String genre  = bGenre.getText().trim();
        String copStr = bCopies.getText().trim();
        if (title.isEmpty()||author.isEmpty()){warn("Title and Author are required."); return;}
        int copies=1;
        try { if (!copStr.isEmpty()) copies=Integer.parseInt(copStr); }
        catch (NumberFormatException ex){warn("Copies must be a number."); return;}

        try (Connection conn=DBConnection.getConnection()){
            PreparedStatement ps=conn.prepareStatement(
                "INSERT INTO books(title,author,genre,total_copies,available) VALUES(?,?,?,?,?)");
            ps.setString(1,title); ps.setString(2,author);
            ps.setString(3,genre); ps.setInt(4,copies); ps.setInt(5,copies);
            ps.executeUpdate();
            info("✅  Book added: " + title);
            clearBookForm(); loadBooks();
        } catch (SQLException ex){dbErr(ex);}
    }

    private void updateBook() {
        int row=bookTable.getSelectedRow();
        if (row==-1){warn("Select a book row first.");return;}
        int id=(int)bookModel.getValueAt(row,0);
        String title=bTitle.getText().trim(), author=bAuthor.getText().trim();
        String genre=bGenre.getText().trim(),  copStr=bCopies.getText().trim();
        if (title.isEmpty()||author.isEmpty()){warn("Title and Author required.");return;}
        int copies=1;
        try { if (!copStr.isEmpty()) copies=Integer.parseInt(copStr); }
        catch (NumberFormatException ex){warn("Copies must be a number."); return;}

        try (Connection conn=DBConnection.getConnection()){
            PreparedStatement ps=conn.prepareStatement(
                "UPDATE books SET title=?,author=?,genre=?,total_copies=? WHERE book_id=?");
            ps.setString(1,title); ps.setString(2,author);
            ps.setString(3,genre); ps.setInt(4,copies); ps.setInt(5,id);
            ps.executeUpdate();
            info("✅  Book updated.");
            loadBooks();
        } catch (SQLException ex){dbErr(ex);}
    }

    private void deleteBook() {
        int row=bookTable.getSelectedRow();
        if (row==-1){warn("Select a book row first.");return;}
        int id=(int)bookModel.getValueAt(row,0);
        String title=(String)bookModel.getValueAt(row,1);

        int ok=JOptionPane.showConfirmDialog(this,
            "Delete book: \""+title+"\"?\nThis will also delete its borrow records.",
            "Confirm Delete",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
        if (ok!=JOptionPane.YES_OPTION) return;

        try (Connection conn=DBConnection.getConnection()){
            conn.prepareStatement("DELETE FROM borrow_records WHERE book_id="+id).executeUpdate();
            PreparedStatement ps=conn.prepareStatement("DELETE FROM books WHERE book_id=?");
            ps.setInt(1,id);
            ps.executeUpdate();
            info("🗑️  Book deleted.");
            clearBookForm(); loadBooks(); loadBorrowRecords(null);
        } catch (SQLException ex){dbErr(ex);}
    }

    private void searchBooks() {
        String kw=bSearch.getText().trim();
        if (kw.isEmpty()){loadBooks();return;}
        bookModel.setRowCount(0);
        try (Connection conn=DBConnection.getConnection()){
            PreparedStatement ps=conn.prepareStatement(
                "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR genre LIKE ? ORDER BY title");
            String w="%"+kw+"%";
            ps.setString(1,w); ps.setString(2,w); ps.setString(3,w);
            ResultSet rs=ps.executeQuery();
            while (rs.next()) addBookRow(rs);
        } catch (SQLException ex){dbErr(ex);}
    }

    private void loadBooks() {
        bookModel.setRowCount(0);
        try (Connection conn=DBConnection.getConnection()){
            ResultSet rs=conn.prepareStatement(
                "SELECT * FROM books ORDER BY title").executeQuery();
            while (rs.next()) addBookRow(rs);
        } catch (SQLException ex){dbErr(ex);}
    }

    private void addBookRow(ResultSet rs) throws SQLException {
        bookModel.addRow(new Object[]{
            rs.getInt("book_id"), rs.getString("title"), rs.getString("author"),
            rs.getString("genre"), rs.getInt("total_copies"),
            rs.getInt("available"), rs.getString("added_date")
        });
    }

    private void fillBookForm() {
        int row=bookTable.getSelectedRow(); if (row==-1) return;
        bTitle.setText ((String)bookModel.getValueAt(row,1));
        bAuthor.setText((String)bookModel.getValueAt(row,2));
        bGenre.setText ((String)bookModel.getValueAt(row,3));
        bCopies.setText(bookModel.getValueAt(row,4).toString());
    }
    private void clearBookForm(){
        bTitle.setText(""); bAuthor.setText(""); bGenre.setText("");
        bCopies.setText(""); bSearch.setText(""); bookTable.clearSelection();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  DB — MEMBERS
    // ─────────────────────────────────────────────────────────────────────────
    private void addMember() {
        String name=mName.getText().trim(), email=mEmail.getText().trim();
        if (name.isEmpty()||email.isEmpty()){warn("Name and Email required.");return;}
        try (Connection conn=DBConnection.getConnection()){
            PreparedStatement ps=conn.prepareStatement(
                "INSERT INTO members(name,email,phone,address) VALUES(?,?,?,?)");
            ps.setString(1,name); ps.setString(2,email);
            ps.setString(3,mPhone.getText().trim()); ps.setString(4,mAddress.getText().trim());
            ps.executeUpdate();
            info("✅  Member added."); clearMemForm(); loadMembers();
        } catch (SQLException ex){dbErr(ex);}
    }

    private void updateMember() {
        int row=memTable.getSelectedRow(); if (row==-1){warn("Select a member row.");return;}
        int id=(int)memModel.getValueAt(row,0);
        String name=mName.getText().trim(), email=mEmail.getText().trim();
        if (name.isEmpty()||email.isEmpty()){warn("Name and Email required.");return;}
        try (Connection conn=DBConnection.getConnection()){
            PreparedStatement ps=conn.prepareStatement(
                "UPDATE members SET name=?,email=?,phone=?,address=? WHERE id=?");
            ps.setString(1,name); ps.setString(2,email);
            ps.setString(3,mPhone.getText().trim()); ps.setString(4,mAddress.getText().trim());
            ps.setInt(5,id);
            ps.executeUpdate();
            info("✅  Member updated."); loadMembers();
        } catch (SQLException ex){dbErr(ex);}
    }

    private void deleteMember() {
        int row=memTable.getSelectedRow(); if (row==-1){warn("Select a member row.");return;}
        int id=(int)memModel.getValueAt(row,0);
        String name=(String)memModel.getValueAt(row,1);
        int ok=JOptionPane.showConfirmDialog(this,
            "Delete member: "+name+"?\nAlso deletes their borrow records.",
            "Confirm",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
        if (ok!=JOptionPane.YES_OPTION) return;
        try (Connection conn=DBConnection.getConnection()){
            conn.prepareStatement("DELETE FROM borrow_records WHERE member_id="+id).executeUpdate();
            PreparedStatement ps=conn.prepareStatement("DELETE FROM members WHERE id=?");
            ps.setInt(1,id); ps.executeUpdate();
            info("🗑️  Member deleted."); clearMemForm(); loadMembers(); loadBorrowRecords(null);
        } catch (SQLException ex){dbErr(ex);}
    }

    private void loadMembers() {
        memModel.setRowCount(0);
        try (Connection conn=DBConnection.getConnection()){
            ResultSet rs=conn.prepareStatement(
                "SELECT * FROM members ORDER BY name").executeQuery();
            while (rs.next())
                memModel.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                    rs.getString("phone"), rs.getString("address"), rs.getString("joined_date")
                });
        } catch (SQLException ex){dbErr(ex);}
    }

    private void fillMemForm(){
        int row=memTable.getSelectedRow(); if (row==-1) return;
        mName.setText   ((String)memModel.getValueAt(row,1));
        mEmail.setText  ((String)memModel.getValueAt(row,2));
        mPhone.setText  ((String)memModel.getValueAt(row,3));
        mAddress.setText((String)memModel.getValueAt(row,4));
    }
    private void clearMemForm(){
        mName.setText(""); mEmail.setText(""); mPhone.setText("");
        mAddress.setText(""); memTable.clearSelection();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  DB — BORROW RECORDS
    // ─────────────────────────────────────────────────────────────────────────
    private void markReturned() {
        int row=borTable.getSelectedRow();
        if (row==-1){warn("Select a borrow record row first.");return;}
        String status=(String)borModel.getValueAt(row,6);
        if ("Returned".equalsIgnoreCase(status)){warn("This book is already returned.");return;}

        int recId =(int)borModel.getValueAt(row,0);
        int bookId; // we need book_id — fetch from DB
        try (Connection conn=DBConnection.getConnection()){
            PreparedStatement ps=conn.prepareStatement(
                "SELECT book_id FROM borrow_records WHERE record_id=?");
            ps.setInt(1,recId);
            ResultSet rs=ps.executeQuery();
            if (!rs.next()){warn("Record not found.");return;}
            bookId=rs.getInt("book_id");

            // update record
            PreparedStatement upd=conn.prepareStatement(
                "UPDATE borrow_records SET status='Returned', return_date=NOW() WHERE record_id=?");
            upd.setInt(1,recId); upd.executeUpdate();

            // restore book availability
            PreparedStatement upd2=conn.prepareStatement(
                "UPDATE books SET available=available+1 WHERE book_id=?");
            upd2.setInt(1,bookId); upd2.executeUpdate();

            info("✅  Book marked as Returned. Availability restored.");
            loadBorrowRecords(null); loadBooks();
        } catch (SQLException ex){dbErr(ex);}
    }

    private void loadBorrowRecords(String statusFilter) {
        borModel.setRowCount(0);
        StringBuilder sql=new StringBuilder(
            "SELECT br.record_id, m.name AS member_name, b.title AS book_title, " +
            "br.borrow_date, br.due_date, br.return_date, br.status " +
            "FROM borrow_records br " +
            "JOIN members m ON br.member_id=m.id " +
            "JOIN books   b ON br.book_id=b.book_id " +
            "WHERE 1=1");
        if (statusFilter!=null) sql.append(" AND br.status=?");
        sql.append(" ORDER BY br.borrow_date DESC");

        try (Connection conn=DBConnection.getConnection()){
            PreparedStatement ps=conn.prepareStatement(sql.toString());
            if (statusFilter!=null) ps.setString(1,statusFilter);
            ResultSet rs=ps.executeQuery();
            while (rs.next())
                borModel.addRow(new Object[]{
                    rs.getInt   ("record_id"),
                    rs.getString("member_name"),
                    rs.getString("book_title"),
                    rs.getString("borrow_date"),
                    rs.getString("due_date"),
                    rs.getString("return_date"),
                    rs.getString("status")
                });
            refreshBorStats(conn);
        } catch (SQLException ex){dbErr(ex);}
    }

    private void refreshBorStats(Connection conn){
        lbBorTotal   .setText("<html><center><b>"+borCount(conn,null)         +"</b><br><small>Total</small></center></html>");
        lbBorActive  .setText("<html><center><b>"+borCount(conn,"Borrowed")   +"</b><br><small>Borrowed</small></center></html>");
        lbBorReturned.setText("<html><center><b>"+borCount(conn,"Returned")   +"</b><br><small>Returned</small></center></html>");
    }
    private int borCount(Connection conn,String st){
        try {
            String sql=st==null?"SELECT COUNT(*) FROM borrow_records"
                               :"SELECT COUNT(*) FROM borrow_records WHERE status=?";
            PreparedStatement ps=conn.prepareStatement(sql);
            if (st!=null) ps.setString(1,st);
            ResultSet rs=ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e){e.printStackTrace();}
        return 0;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  UI FACTORY HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel formPanel(){
        JPanel p=new JPanel();
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(C_PANEL);
        p.setBorder(new EmptyBorder(20,16,20,16));
        p.setPreferredSize(new Dimension(250,0));
        return p;
    }

    private JPanel tablePanel(String title, JTable tbl, JButton refreshBtn){
        JPanel p=new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(16,12,16,16));

        JPanel topRow=new JPanel(new BorderLayout());
        topRow.setOpaque(false); topRow.setBorder(new EmptyBorder(0,0,10,0));
        JLabel lbl=new JLabel(title);
        lbl.setFont(new Font("Georgia",Font.BOLD,15));
        lbl.setForeground(C_TXT);
        topRow.add(lbl,BorderLayout.WEST);
        topRow.add(refreshBtn,BorderLayout.EAST);
        p.add(topRow,BorderLayout.NORTH);

        JScrollPane sp=new JScrollPane(tbl);
        sp.setBorder(BorderFactory.createLineBorder(new Color(80,40,12)));
        sp.getViewport().setBackground(C_ROW_A);
        p.add(sp,BorderLayout.CENTER);
        return p;
    }

    private JTable mkTable(DefaultTableModel mdl, int[] widths){
        JTable t=new JTable(mdl);
        styleJTable(t,widths);
        return t;
    }

    private void styleJTable(JTable t, int[] widths){
        t.setFont(new Font("Segoe UI",Font.PLAIN,13));
        t.setRowHeight(32);
        t.setGridColor(new Color(50,25,8));
        t.setShowGrid(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setBackground(C_ROW_A);
        t.setSelectionBackground(C_SEL);
        t.setSelectionForeground(Color.WHITE);
        for (int i=0;i<widths.length&&i<t.getColumnCount();i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JTableHeader hdr=t.getTableHeader();
        hdr.setBackground(C_HDR);
        hdr.setForeground(Color.WHITE);
        hdr.setFont(new Font("Segoe UI",Font.BOLD,13));
        hdr.setPreferredSize(new Dimension(0,36));
    }

    private void applyRowStyle(Component c, JTable t, int row){
        if (t.isRowSelected(row)){c.setBackground(C_SEL);c.setForeground(Color.WHITE);}
        else {c.setBackground(row%2==0?C_ROW_A:C_ROW_B);c.setForeground(C_TBL_FG);}
    }

    private JLabel statCard(String val,String lbl,Color color){
        JLabel l=new JLabel("<html><center><b>"+val+"</b><br><small>"+lbl+"</small></center></html>",SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI",Font.PLAIN,12));
        l.setForeground(color);
        l.setOpaque(true);
        l.setBackground(new Color(color.getRed()/8,color.getGreen()/8,color.getBlue()/8));
        l.setBorder(BorderFactory.createLineBorder(color.darker(),1));
        return l;
    }

    private void heading(JPanel p,String t){
        JLabel l=new JLabel(t); l.setFont(new Font("Georgia",Font.BOLD,14));
        l.setForeground(C_TXT); l.setAlignmentX(LEFT_ALIGNMENT); p.add(l);
    }
    private void fieldLbl(JPanel p,String t){
        JLabel l=new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,12));
        l.setForeground(C_DIM); l.setAlignmentX(LEFT_ALIGNMENT); p.add(l);
    }
    private JTextField tf(JPanel p){
        JTextField f=new JTextField();
        f.setFont(new Font("Segoe UI",Font.PLAIN,13));
        f.setForeground(C_TXT); f.setBackground(C_IN_BG); f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_IN_BDR), new EmptyBorder(6,10,6,10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,36));
        f.setAlignmentX(LEFT_ALIGNMENT); p.add(f); return f;
    }
    private void gap(JPanel p,int h){p.add(Box.createVerticalStrut(h));}
    private void divider(JPanel p){
        JSeparator s=new JSeparator(); s.setForeground(new Color(70,35,10));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE,1)); p.add(s);
    }
    private void styleCombo(JComboBox<String> cb){
        cb.setFont(new Font("Segoe UI",Font.PLAIN,13));
        cb.setBackground(C_IN_BG); cb.setForeground(C_TXT);
        cb.setAlignmentX(LEFT_ALIGNMENT); cb.setMaximumSize(new Dimension(Integer.MAX_VALUE,36));
    }
    private JButton mkBtn(String text,Color bg,ActionListener al){
        JButton b=new JButton(text);
        b.setFont(new Font("Segoe UI",Font.BOLD,13)); b.setForeground(Color.WHITE);
        b.setBackground(bg); b.setFocusPainted(false); b.setBorderPainted(false);
        b.setOpaque(true); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8,14,8,14));
        Color dark=bg.darker();
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){b.setBackground(dark);}
            public void mouseExited (MouseEvent e){b.setBackground(bg);  }
        });
        if (al!=null) b.addActionListener(al); return b;
    }
    private void info (String m){JOptionPane.showMessageDialog(this,m,"Info",   JOptionPane.INFORMATION_MESSAGE);}
    private void warn (String m){JOptionPane.showMessageDialog(this,m,"Warning",JOptionPane.WARNING_MESSAGE);    }
    private void dbErr(SQLException ex){
        JOptionPane.showMessageDialog(this,"DB Error:\n"+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}

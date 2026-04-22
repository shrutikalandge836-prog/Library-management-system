package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * Member Dashboard — Smart Library CMS
 * ─────────────────────────────────────────────────────────────
 *  TAB 1 — Browse & Borrow Books
 *    ✅ View all available books
 *    ✅ Search books by title / author / genre
 *    ✅ Borrow a book (availability check + due date auto set to +14 days)
 *    ✅ Book availability shown in colour (green=available, red=none)
 *
 *  TAB 2 — My Borrow History
 *    ✅ View OWN borrow records only (WHERE member_id = ?)
 *    ✅ Status colour (Borrowed=amber, Returned=green, Overdue=red)
 *    ✅ Quick stats: total borrowed / active / returned
 * ─────────────────────────────────────────────────────────────
 */
public class MemberDashboard extends JFrame {

    private final String memberName;
    private final int    memberId;

    // ── Browse tab ────────────────────────────────────────────────────────────
    private JTable            browseTable;
    private DefaultTableModel browseModel;
    private JTextField        browseSearch;

    // ── History tab ───────────────────────────────────────────────────────────
    private JTable            histTable;
    private DefaultTableModel histModel;
    private JLabel            lbMyTotal, lbMyActive, lbMyReturned;

    // ── palette (warm amber + dark leather) ──────────────────────────────────
    private static final Color C_BG      = new Color( 14,  8,   2);
    private static final Color C_PANEL   = new Color( 30, 18,   5);
    private static final Color C_HDR     = new Color( 75, 42,  10);
    private static final Color C_GREEN   = new Color( 34,197,  94);
    private static final Color C_BLUE    = new Color( 59,130, 246);
    private static final Color C_RED     = new Color(220, 53,  53);
    private static final Color C_AMBER   = new Color(251,191,  36);
    private static final Color C_BORROW  = new Color(180, 90,  20);
    private static final Color C_SLATE   = new Color( 90, 60,  25);
    private static final Color C_TXT     = new Color(255,240, 210);
    private static final Color C_DIM     = new Color(185,145,  90);
    private static final Color C_IN_BG   = new Color( 35, 20,   6);
    private static final Color C_IN_BDR  = new Color( 85, 50,  15);
    private static final Color C_ROW_A   = new Color( 16,  9,   2);
    private static final Color C_ROW_B   = new Color( 22, 13,   4);
    private static final Color C_SEL     = new Color( 85, 45,  10);
    private static final Color C_TBL_FG  = new Color(240,215, 175);

    public MemberDashboard(String memberName, int memberId) {
        this.memberName = memberName;
        this.memberId   = memberId;

        setTitle("Member Dashboard  ·  " + memberName);
        setSize(1180, 730);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(950, 600));
        getContentPane().setBackground(C_BG);

        buildUI();
        loadBrowse();
        loadHistory();
        setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI",Font.BOLD,13));
        tabs.setBackground(C_BG);
        tabs.setForeground(C_TXT);
        tabs.setBorder(new EmptyBorder(6,6,6,6));

        tabs.addTab("📖  Browse & Borrow",    buildBrowseTab());
        tabs.addTab("📋  My Borrow History",   buildHistoryTab());

        add(tabs, BorderLayout.CENTER);
    }

    // ── TOP BAR ──────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_PANEL);
        p.setBorder(new EmptyBorder(12,22,12,22));

        JLabel lTitle = new JLabel("📚  Smart Library CMS  —  Member Portal");
        lTitle.setFont(new Font("Georgia",Font.BOLD,17));
        lTitle.setForeground(C_TXT);
        p.add(lTitle, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        right.setOpaque(false);

        // member info from DB
        JLabel lUser = new JLabel("👤  " + memberName);
        lUser.setFont(new Font("Segoe UI",Font.PLAIN,12));
        lUser.setForeground(C_DIM);
        right.add(lUser);
        right.add(mkBtn("Logout", C_RED, e -> { dispose(); new Login(); }));
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TAB 1 — BROWSE & BORROW
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildBrowseTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);

        // ── left panel ────────────────────────────────────────────────────────
        JPanel left = formPanel();
        heading(left,"🔍  Find a Book"); gap(left,12);

        fieldLbl(left,"Search Title / Author / Genre"); gap(left,5);
        browseSearch = tf(left); gap(left,8);

        JButton btnSrch = mkBtn("Search Books", C_BLUE, e -> {
            String kw=browseSearch.getText().trim();
            loadBrowse(kw.isEmpty()?null:kw);
        });
        btnSrch.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        btnSrch.setAlignmentX(LEFT_ALIGNMENT);
        left.add(btnSrch); gap(left,6);

        JButton btnAll = mkBtn("↩  Show All", C_SLATE, e -> loadBrowse());
        btnAll.setMaximumSize(new Dimension(Integer.MAX_VALUE,36));
        btnAll.setAlignmentX(LEFT_ALIGNMENT);
        left.add(btnAll);
        gap(left,20); divider(left); gap(left,16);

        heading(left,"📥  Borrow a Book"); gap(left,8);

        JLabel howTo = new JLabel("<html>" +
            "<b>How to borrow:</b><br>" +
            "① Click an available book row<br>" +
            "② Click the Borrow button below<br>" +
            "③ Due date = today + 14 days<br><br>" +
            "<span style='color:#daa520'>⚠ Books with 0 available cannot be borrowed.</span>" +
            "</html>");
        howTo.setFont(new Font("Segoe UI",Font.PLAIN,12));
        howTo.setForeground(C_DIM);
        howTo.setAlignmentX(LEFT_ALIGNMENT);
        left.add(howTo); gap(left,14);

        JButton btnBorrow = mkBtn("📥  BORROW SELECTED BOOK", C_BORROW, e -> borrowBook());
        btnBorrow.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        btnBorrow.setAlignmentX(LEFT_ALIGNMENT);
        left.add(btnBorrow);
        left.add(Box.createVerticalGlue());

        JLabel note = new JLabel("<html><i>Green = Available &nbsp;·&nbsp; Red = Unavailable</i></html>");
        note.setFont(new Font("Segoe UI",Font.PLAIN,11));
        note.setForeground(C_DIM);
        note.setAlignmentX(LEFT_ALIGNMENT);
        left.add(note);

        // ── table ──────────────────────────────────────────────────────────────
        String[] cols = {"ID","Title","Author","Genre","Total Copies","Available"};
        browseModel = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        browseTable = new JTable(browseModel){
            public Component prepareRenderer(TableCellRenderer r, int row, int col){
                Component c=super.prepareRenderer(r,row,col);
                if (isRowSelected(row)){c.setBackground(C_SEL);c.setForeground(Color.WHITE);}
                else {
                    c.setBackground(row%2==0?C_ROW_A:C_ROW_B);
                    if (col==5 && !isRowSelected(row)){
                        try {
                            int av=Integer.parseInt(getValueAt(row,col).toString());
                            c.setForeground(av>0?C_GREEN:C_RED);
                        } catch (Exception ignored){c.setForeground(C_TBL_FG);}
                    } else { c.setForeground(C_TBL_FG); }
                }
                return c;
            }
        };
        styleJTable(browseTable, new int[]{42,260,160,110,90,80});

        JPanel center = tablePanel("Available Books", browseTable,
            mkBtn("🔄 Refresh",C_SLATE,e->loadBrowse()));
        p.add(left,BorderLayout.WEST);
        p.add(center,BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TAB 2 — MY BORROW HISTORY
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildHistoryTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);

        // ── left ──────────────────────────────────────────────────────────────
        JPanel left = formPanel();
        heading(left,"📊  My Statistics"); gap(left,10);

        JPanel statGrid = new JPanel(new GridLayout(1,3,6,0));
        statGrid.setOpaque(false);
        statGrid.setAlignmentX(LEFT_ALIGNMENT);
        statGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE,60));
        lbMyTotal    = statCard("—","Total",   C_BLUE);
        lbMyActive   = statCard("—","Borrowed",C_AMBER);
        lbMyReturned = statCard("—","Returned",C_GREEN);
        statGrid.add(lbMyTotal); statGrid.add(lbMyActive); statGrid.add(lbMyReturned);
        left.add(statGrid); gap(left,18); divider(left); gap(left,14);

        heading(left,"ℹ️  Legend"); gap(left,8);
        String[][] legend = {
            {"🟡","Borrowed  — book still with you"},
            {"🟢","Returned  — book given back"},
            {"🔴","Overdue   — past due date"}
        };
        for (String[] row : legend){
            JLabel l=new JLabel(row[0]+" "+row[1]);
            l.setFont(new Font("Segoe UI",Font.PLAIN,12));
            l.setForeground(C_DIM);
            l.setAlignmentX(LEFT_ALIGNMENT);
            left.add(l); gap(left,6);
        }
        gap(left,10); divider(left); gap(left,12);

        JButton btnRefresh = mkBtn("🔄  Refresh History", C_SLATE, e -> loadHistory());
        btnRefresh.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        btnRefresh.setAlignmentX(LEFT_ALIGNMENT);
        left.add(btnRefresh);
        left.add(Box.createVerticalGlue());

        JLabel note = new JLabel("<html><i>You can only view your own history.<br>Contact Admin to return a book.</i></html>");
        note.setFont(new Font("Segoe UI",Font.PLAIN,11));
        note.setForeground(C_DIM);
        note.setAlignmentX(LEFT_ALIGNMENT);
        left.add(note);

        // ── table ──────────────────────────────────────────────────────────────
        String[] cols = {"Rec.ID","Book Title","Author","Borrow Date","Due Date","Return Date","Status"};
        histModel = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        histTable = new JTable(histModel){
            public Component prepareRenderer(TableCellRenderer r, int row, int col){
                Component c=super.prepareRenderer(r,row,col);
                if (isRowSelected(row)){c.setBackground(C_SEL);c.setForeground(Color.WHITE);}
                else {
                    c.setBackground(row%2==0?C_ROW_A:C_ROW_B);
                    if (col==6 && !isRowSelected(row)){
                        String v=(String)getValueAt(row,col);
                        if ("Returned".equalsIgnoreCase(v))  c.setForeground(C_GREEN);
                        else if ("Overdue".equalsIgnoreCase(v)) c.setForeground(C_RED);
                        else c.setForeground(C_AMBER);
                    } else { c.setForeground(C_TBL_FG); }
                }
                return c;
            }
        };
        styleJTable(histTable, new int[]{55,220,140,145,145,145,95});

        JPanel center = tablePanel("My Borrow History", histTable,
            mkBtn("🔄 Refresh",C_SLATE,e->loadHistory()));
        p.add(left,BorderLayout.WEST);
        p.add(center,BorderLayout.CENTER);
        return p;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  DB — BROWSE
    // ─────────────────────────────────────────────────────────────────────────
    private void loadBrowse(){ loadBrowse(null); }

    private void loadBrowse(String keyword){
        browseModel.setRowCount(0);
        StringBuilder sql=new StringBuilder("SELECT * FROM books WHERE 1=1");
        if (keyword!=null) sql.append(" AND (title LIKE ? OR author LIKE ? OR genre LIKE ?)");
        sql.append(" ORDER BY title");
        try (Connection conn=DBConnection.getConnection()){
            PreparedStatement ps=conn.prepareStatement(sql.toString());
            if (keyword!=null){
                String w="%"+keyword+"%";
                ps.setString(1,w); ps.setString(2,w); ps.setString(3,w);
            }
            ResultSet rs=ps.executeQuery();
            while (rs.next())
                browseModel.addRow(new Object[]{
                    rs.getInt("book_id"), rs.getString("title"), rs.getString("author"),
                    rs.getString("genre"), rs.getInt("total_copies"), rs.getInt("available")
                });
        } catch (SQLException ex){dbErr(ex);}
    }

    private void borrowBook(){
        int row=browseTable.getSelectedRow();
        if (row==-1){warn("Please select a book row first.");return;}

        int    bookId    = (int)    browseModel.getValueAt(row,0);
        String bookTitle = (String) browseModel.getValueAt(row,1);
        int    available = (int)    browseModel.getValueAt(row,5);

        if (available<=0){
            warn("Sorry! \""+bookTitle+"\" has no available copies right now.\nPlease check back later.");
            return;
        }

        int ok=JOptionPane.showConfirmDialog(this,
            "Borrow: \""+bookTitle+"\"?\nDue date: today + 14 days.",
            "Confirm Borrow",JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
        if (ok!=JOptionPane.YES_OPTION) return;

        try (Connection conn=DBConnection.getConnection()){
            // Insert borrow record
            PreparedStatement ps=conn.prepareStatement(
                "INSERT INTO borrow_records(member_id,book_id,borrow_date,due_date,status) " +
                "VALUES(?,?,NOW(),DATE_ADD(NOW(),INTERVAL 14 DAY),'Borrowed')");
            ps.setInt(1,memberId); ps.setInt(2,bookId);
            ps.executeUpdate();

            // Decrease availability
            PreparedStatement upd=conn.prepareStatement(
                "UPDATE books SET available=available-1 WHERE book_id=?");
            upd.setInt(1,bookId); upd.executeUpdate();

            info("✅  You borrowed \""+bookTitle+"\"!\nPlease return within 14 days.");
            loadBrowse(); loadHistory();
        } catch (SQLException ex){dbErr(ex);}
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  DB — HISTORY
    // ─────────────────────────────────────────────────────────────────────────
    private void loadHistory(){
        histModel.setRowCount(0);
        try (Connection conn=DBConnection.getConnection()){
            PreparedStatement ps=conn.prepareStatement(
                "SELECT br.record_id, b.title, b.author, " +
                "br.borrow_date, br.due_date, br.return_date, br.status " +
                "FROM borrow_records br " +
                "JOIN books b ON br.book_id=b.book_id " +
                "WHERE br.member_id=? ORDER BY br.borrow_date DESC");
            ps.setInt(1,memberId);
            ResultSet rs=ps.executeQuery();
            while (rs.next())
                histModel.addRow(new Object[]{
                    rs.getInt   ("record_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("borrow_date"),
                    rs.getString("due_date"),
                    rs.getString("return_date"),
                    rs.getString("status")
                });
            refreshMyStats(conn);
        } catch (SQLException ex){dbErr(ex);}
    }

    private void refreshMyStats(Connection conn){
        lbMyTotal   .setText("<html><center><b>"+myCount(conn,null)        +"</b><br><small>Total</small></center></html>");
        lbMyActive  .setText("<html><center><b>"+myCount(conn,"Borrowed")  +"</b><br><small>Borrowed</small></center></html>");
        lbMyReturned.setText("<html><center><b>"+myCount(conn,"Returned")  +"</b><br><small>Returned</small></center></html>");
    }
    private int myCount(Connection conn,String status){
        try {
            String sql=status==null
                ?"SELECT COUNT(*) FROM borrow_records WHERE member_id=?"
                :"SELECT COUNT(*) FROM borrow_records WHERE member_id=? AND status=?";
            PreparedStatement ps=conn.prepareStatement(sql);
            ps.setInt(1,memberId);
            if (status!=null) ps.setString(2,status);
            ResultSet rs=ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e){e.printStackTrace();}
        return 0;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  UI HELPERS
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel formPanel(){
        JPanel p=new JPanel();
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(C_PANEL);
        p.setBorder(new EmptyBorder(20,16,20,16));
        p.setPreferredSize(new Dimension(245,0));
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
        hdr.setBackground(C_HDR); hdr.setForeground(Color.WHITE);
        hdr.setFont(new Font("Segoe UI",Font.BOLD,13));
        hdr.setPreferredSize(new Dimension(0,36));
    }

    private JLabel statCard(String val,String lbl,Color color){
        JLabel l=new JLabel("<html><center><b>"+val+"</b><br><small>"+lbl+"</small></center></html>",SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI",Font.PLAIN,12)); l.setForeground(color); l.setOpaque(true);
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

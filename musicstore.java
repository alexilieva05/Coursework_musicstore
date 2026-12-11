import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class musicstore {
    JScrollPane scrollPane;
    JTable table;

    String connectionUrl =
        "jdbc:sqlserver://localhost:1433;"
        + "DatabaseName=musicstore;encrypt=true;"
        + "trustServerCertificate=true;user=sa;password=infdb@dm1n";

    public JMenuBar createMenuBar() {
        JMenuBar menuBar;
        JMenu menu;
        JMenuItem menuItem;

        menuBar = new JMenuBar();

        menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        menuItem = new JMenuItem("Create new", KeyEvent.VK_N);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        menu.add(menuItem);
        menuItem = new JMenuItem("Delete row", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        menu.add(menuItem);
        menuItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        return menuBar;
    }

    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(500, 100));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        scrollPane = new JScrollPane(table);

        contentPane.add(scrollPane, BorderLayout.CENTER);

        return contentPane;
    }

    private TableModel selectData() {
        try {
            Connection conn = DriverManager.getConnection(connectionUrl);
            Statement stmt = conn.createStatement();
            // Changed 'books' to 'Albums'
            String strSelect = "select * from Albums order by id";
            ResultSet rset = stmt.executeQuery(strSelect);

            Vector<String> columnNames = new Vector<>();
            columnNames.add("ID");
            columnNames.add("Album");
            columnNames.add("Artist");
            columnNames.add("Price");
            columnNames.add("Year");

            Vector<Vector<String>> data = new Vector<>();

            while (rset.next()) {
                int id = rset.getInt("id");
                // Corrected variable names to match the database columns
                String album = rset.getString("album");
                String artist = rset.getString("artist");
                double price = rset.getDouble("price");
                int year = rset.getInt("year");

                Vector<String> currentRow = new Vector<>();
                currentRow.add(id + "");
                currentRow.add(album);
                currentRow.add(artist);
                currentRow.add(price + "");
                currentRow.add(year + "");

                data.add(currentRow);
            }
            return new DefaultTableModel(data, columnNames);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return null;
    }

    private void refreshTable() {
        table.setModel(selectData());
    }

    private void createNew() {
        JFrame frame = new JFrame("Create new");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel contentPane = new JPanel(new FlowLayout());
        
        contentPane.add(new JLabel("ID"));
        JTextField tfId = new JTextField(2);
        contentPane.add(tfId);
        
        contentPane.add(new JLabel("Album"));
        JTextField tfAlbum = new JTextField(20); // Renamed from tfTitle
        contentPane.add(tfAlbum);
        
        contentPane.add(new JLabel("Artist"));
        JTextField tfArtist = new JTextField(20); // Renamed from tfAuthor
        contentPane.add(tfArtist);
        
        contentPane.add(new JLabel("Price"));
        JTextField tfPrice = new JTextField(4);
        contentPane.add(tfPrice);
        
        contentPane.add(new JLabel("Year"));
        JTextField tfYear = new JTextField(4); // Renamed from tfQty
        contentPane.add(tfYear);
       
        Button bInsert = new Button("Insert");
        bInsert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    // Fixed the variables being passed to match the new text fields
                    if (insertData(Integer.parseInt(tfId.getText()),
                            tfAlbum.getText(), tfArtist.getText(), Float.parseFloat(tfPrice.getText()),
                            Integer.parseInt(tfYear.getText()))) {
                        frame.dispose();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(scrollPane, ex.toString());
                }
            }
        });
        contentPane.add(bInsert);
        frame.add(contentPane);
        frame.pack();
        frame.setVisible(true);
    }

    private void deleteRow() {
        try {
            Connection conn = DriverManager.getConnection(connectionUrl);
            // Changed 'albums' to 'Albums' (case sensitive)
            String sqlDelete = "delete from Albums where id=?";
           
            int row = table.getSelectedRow();
            
            // Added a check to prevent crashing if no row is clicked
            if (row == -1) {
                JOptionPane.showMessageDialog(scrollPane, "Please select a row to delete.");
                return;
            }
            
            int id = Integer.parseInt(table.getModel().getValueAt(row, 0).toString());

            PreparedStatement pstmt = conn.prepareStatement(sqlDelete);
            pstmt.setInt(1, id);
            pstmt.execute();
            pstmt.close();
            
            // Refresh table after deleting
            refreshTable(); 
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
    }

    private boolean insertData(int id, String album, String artist, float price, int year) {
        try {
            Connection conn = DriverManager.getConnection(connectionUrl);
            // Changed 'books' to 'Albums'
            String sqlInsert = "insert into Albums (id, album, artist, price, year)"
                    + " values (?, ?, ?, ?, ?)";
           
            PreparedStatement pstmt = conn.prepareStatement(sqlInsert);
            pstmt.setInt(1, id);
            pstmt.setString(2, album);
            pstmt.setString(3, artist);
            pstmt.setFloat(4, price);
            pstmt.setInt(5, year);
           
            pstmt.execute();
            pstmt.close();
            
            // Refresh table after inserting
            refreshTable(); 
            
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return false;
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("CourseWork Demo_Alexandra Ilieva 24180141");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        musicstore demo = new musicstore();
        frame.setJMenuBar(demo.createMenuBar());
        frame.setContentPane(demo.createContentPane());

        frame.pack();
        frame.setLocationRelativeTo(null); // Centers the window on screen
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }
}
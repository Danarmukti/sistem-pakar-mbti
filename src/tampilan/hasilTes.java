/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package tampilan;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import custom.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import koneksi.db_koneksi;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;


public class hasilTes extends javax.swing.JPanel {
private final Connection conn = new db_koneksi().connect();
    DefaultTableModel tabmode;
    
    private DefaultTableModel data;
   
    Statement stm;
    ResultSet rs;
    
    JasperReport JasperReport;
    JasperDesign JasperDesign;
    JasperPrint JasperPrint;
    Map<String, Object> param = new HashMap<>();
    
    public static String getMBTIResult(int userId) {
        String url = "jdbc:mysql://localhost:3306/sistemmbti";
        String user = "root";
        String password = "";

        Map<Character, Integer> counts = new HashMap<>();
        counts.put('I', 0); counts.put('E', 0);
        counts.put('N', 0); counts.put('S', 0);
        counts.put('F', 0); counts.put('T', 0);
        counts.put('P', 0); counts.put('J', 0);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String query = "SELECT tipe_hasil FROM user_jawaban WHERE user_id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String tipe = rs.getString("tipe_hasil").toUpperCase();
                if (tipe.length() > 0 && counts.containsKey(tipe.charAt(0))) {
                    counts.put(tipe.charAt(0), counts.get(tipe.charAt(0)) + 1);
                }
            }

            StringBuilder finalMBTI = new StringBuilder();
            finalMBTI.append(counts.get('I') >= counts.get('E') ? "I" : "E");
            finalMBTI.append(counts.get('N') >= counts.get('S') ? "N" : "S");
            finalMBTI.append(counts.get('F') >= counts.get('T') ? "F" : "T");
            finalMBTI.append(counts.get('P') >= counts.get('J') ? "P" : "J");

            return finalMBTI.toString();

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    
public List<String> getRekomendasiPosisi(String mbti) {
    List<String> rekomendasi = new ArrayList<>();
    String sql = "SELECT * FROM mbti_pekerjaan WHERE tipe_mbti = ?";
    
    try (Connection conn = new db_koneksi().connect();
         PreparedStatement pst = conn.prepareStatement(sql)) {
        
        pst.setString(1, mbti);
        ResultSet rs = pst.executeQuery();
        
        while (rs.next()) {
            rekomendasi.add(rs.getString("posisi"));
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Gagal mengambil data: " + e.getMessage());
    }
    return rekomendasi;
}

public String getAlasan(String mbti) {
    String alasan = "";
    String sql = "SELECT * FROM mbti_pekerjaan WHERE tipe_mbti = ? Limit 1";
    
    try (Connection conn = new db_koneksi().connect();
         PreparedStatement pst = conn.prepareStatement(sql)) {
        
        pst.setString(1, mbti);
        ResultSet rs = pst.executeQuery();
        
        while (rs.next()) {
            alasan = rs.getString("alasan");
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Gagal mengambil data: " + e.getMessage());
    }
    return alasan;
}

    
    public void dataPekerjaan() {
        jPanel5.setLayout(new GridLayout(0, 1, 10, 10));
        jPanel5.setAlignmentY(CENTER_ALIGNMENT);

        List<String> dataPosisi = getRekomendasiPosisi(getMBTIResult(loginSession.id));

        for (int i = 0; i < dataPosisi.size(); i++) {
            RoundedPanel newPanel = new RoundedPanel();
            newPanel.setBackground(Color.decode("#678464"));
            newPanel.setPreferredSize(new Dimension(200, 40));

            JLabel label = new JLabel(dataPosisi.get(i));
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setForeground(Color.white);
            label.setFont(new Font("Tahoma", Font.BOLD, 16));
            newPanel.setLayout(new BorderLayout());
            newPanel.add(label, BorderLayout.CENTER);

            jPanel5.add(newPanel);
        }

        jPanel5.revalidate();
        jPanel5.repaint();
    }
    
    
    
 public hasilTes() {
    initComponents();
    tipeMbti.setText(getMBTIResult(loginSession.id));
    jLabel1.setText("Hasil Kepribadian dan posisi yang cocok untuk " + loginSession.nama + " adalah...");
    dataPekerjaan();
    jTextArea1.setText(getAlasan(getMBTIResult(loginSession.id)));
}

    
public void printLaporan(String URL, int id, String nama, String username, String email, String pendidikan, String telp) {
        Connection koneksi;
        try {
            HashMap hash = new HashMap();
            hash.put("userId",id);
            hash.put("nama",nama);
            hash.put("username",username);
            hash.put("email",email);
            hash.put("pendidikan",pendidikan);
            hash.put("telp",telp);
            hash.put("mbti",getMBTIResult(loginSession.id));
            String url = URL;
            koneksi = DriverManager.getConnection("jdbc:mysql://localhost:3306/sistemmbti","root","");
            File file = new File(url);
            JasperDesign = JRXmlLoader.load(file);
            JasperReport = JasperCompileManager.compileReport(JasperDesign);
            JasperPrint = JasperFillManager.fillReport(JasperReport, hash, koneksi);
             if (JasperPrint.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data tidak ditemukan untuk laporan ini.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JasperViewer.viewReport(JasperPrint, false);
            }
            System.out.println("Print All");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        roundedPanel2 = new custom.RoundedPanel();
        tipeMbti = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        roundedPanel1 = new custom.RoundedPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jLabel1 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        roundedButton1 = new custom.RoundedButton();
        roundedButton2 = new custom.RoundedButton();

        jPanel1.setBackground(new java.awt.Color(242, 242, 242));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(242, 242, 242));

        jPanel4.setBackground(new java.awt.Color(242, 242, 242));

        jPanel3.setBackground(new java.awt.Color(242, 242, 242));

        roundedPanel2.setBackground(new java.awt.Color(16, 76, 42));

        tipeMbti.setFont(new java.awt.Font("Tahoma", 1, 60)); // NOI18N
        tipeMbti.setForeground(new java.awt.Color(255, 255, 255));
        tipeMbti.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tipeMbti.setText("MBTI");

        javax.swing.GroupLayout roundedPanel2Layout = new javax.swing.GroupLayout(roundedPanel2);
        roundedPanel2.setLayout(roundedPanel2Layout);
        roundedPanel2Layout.setHorizontalGroup(
            roundedPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundedPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tipeMbti, javax.swing.GroupLayout.DEFAULT_SIZE, 326, Short.MAX_VALUE)
                .addContainerGap())
        );
        roundedPanel2Layout.setVerticalGroup(
            roundedPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundedPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tipeMbti, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel5.setBackground(new java.awt.Color(242, 242, 242));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 313, Short.MAX_VALUE)
        );

        roundedPanel1.setBackground(new java.awt.Color(103, 132, 100));

        jScrollPane1.setBorder(null);

        jTextArea1.setEditable(false);
        jTextArea1.setBackground(new java.awt.Color(103, 132, 100));
        jTextArea1.setColumns(20);
        jTextArea1.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jTextArea1.setForeground(new java.awt.Color(255, 255, 255));
        jTextArea1.setLineWrap(true);
        jTextArea1.setRows(5);
        jTextArea1.setText("Penjelasan ");
        jTextArea1.setWrapStyleWord(true);
        jTextArea1.setBorder(null);
        jTextArea1.setCaretColor(new java.awt.Color(103, 132, 100));
        jTextArea1.setDisabledTextColor(new java.awt.Color(103, 132, 100));
        jTextArea1.setFocusable(false);
        jTextArea1.setSelectionColor(new java.awt.Color(103, 132, 100));
        jScrollPane1.setViewportView(jTextArea1);

        javax.swing.GroupLayout roundedPanel1Layout = new javax.swing.GroupLayout(roundedPanel1);
        roundedPanel1.setLayout(roundedPanel1Layout);
        roundedPanel1Layout.setHorizontalGroup(
            roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundedPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 795, Short.MAX_VALUE)
                .addContainerGap())
        );
        roundedPanel1Layout.setVerticalGroup(
            roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundedPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 126, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Hasil Kepribadian dan posisi yang cocok untuk <nama> adalah...");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(2, 2, 2)
                        .addComponent(roundedPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(roundedPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(31, 31, 31)
                        .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(19, 19, 19))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(110, 110, 110)
                        .addComponent(roundedPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addComponent(roundedPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jButton3.setBackground(new java.awt.Color(16, 76, 42));
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Back");
        jButton3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton3MouseClicked(evt);
            }
        });

        roundedButton1.setBorder(null);
        roundedButton1.setText("Cetak");
        roundedButton1.setHoverBackgroundColor(new java.awt.Color(103, 132, 100));
        roundedButton1.setNormalBackgroundColor(new java.awt.Color(16, 76, 42));
        roundedButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                roundedButton1ActionPerformed(evt);
            }
        });

        roundedButton2.setBorder(null);
        roundedButton2.setText("Cetak Hasil Tes");
        roundedButton2.setHoverBackgroundColor(new java.awt.Color(103, 132, 100));
        roundedButton2.setNormalBackgroundColor(new java.awt.Color(16, 76, 42));
        roundedButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                roundedButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(roundedButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(roundedButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton3)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton3)
                    .addComponent(roundedButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(roundedButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel1.add(jPanel2, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jButton3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton3MouseClicked
        jPanel1.removeAll();
                jPanel1.add(new menu().getJPanel1());
                jPanel1.repaint();
                jPanel1.revalidate();
    }//GEN-LAST:event_jButton3MouseClicked

    private void roundedButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_roundedButton2ActionPerformed
       String url = "src/laporan/hasiltes.jrxml";
        String nama = loginSession.nama;
        String username = loginSession.username;
        String email = loginSession.email;
        String pendidikan = loginSession.pendidikan;
        String telp = loginSession.telp;
        int id = loginSession.id;
        
        printLaporan(url,id,nama,username,email,pendidikan,telp);
    }//GEN-LAST:event_roundedButton2ActionPerformed

    private void roundedButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_roundedButton1ActionPerformed
        String url = "src/laporan/pekerjaanMBTI.jrxml";
        String nama = loginSession.nama;
        String username = loginSession.username;
        String email = loginSession.email;
        String pendidikan = loginSession.pendidikan;
        String telp = loginSession.telp;
        int id = loginSession.id;
        
        printLaporan(url,id,nama,username,email,pendidikan,telp);
    }//GEN-LAST:event_roundedButton1ActionPerformed

   
    
    
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextArea jTextArea1;
    private custom.RoundedButton roundedButton1;
    private custom.RoundedButton roundedButton2;
    private custom.RoundedPanel roundedPanel1;
    private custom.RoundedPanel roundedPanel2;
    private javax.swing.JLabel tipeMbti;
    // End of variables declaration//GEN-END:variables

}

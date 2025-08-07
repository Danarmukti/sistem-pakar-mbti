/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package tampilan;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import koneksi.db_koneksi;


public class tesMBTI extends javax.swing.JPanel {

private final Connection conn = new db_koneksi().connect();
    /**
     * Creates new form menuPertanyaan
     */

    int currentIndex = 0;
    ArrayList<Pertanyaan> listPertanyaan = new ArrayList<>();
    ArrayList<Jawaban> jawabanPengguna = new ArrayList<>();

class Pertanyaan {
    String id;
    String pertanyaan;
    String pilihan_a;
    String pilihan_b;
    String tipe_a;
    String tipe_b;

    public Pertanyaan(String id, String teks, String a, String b, String tipe_a, String tipe_b) {
        this.id = id;
        this.pertanyaan = teks;
        this.pilihan_a = a;
        this.pilihan_b = b;
        this.tipe_a = tipe_a;
        this.tipe_b = tipe_b;
    }
}

public void loadPertanyaan() {
    try {

        String sql = "SELECT * FROM pertanyaan ORDER BY id ASC";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            String id = rs.getString("id");
            String teks = rs.getString("isi_pertanyaan");
            String a = rs.getString("pilihan_a");
            String b = rs.getString("pilihan_b");
            String tipe_a = rs.getString("tipe_a");
            String tipe_b = rs.getString("tipe_b");

            listPertanyaan.add(new Pertanyaan(id, teks, a, b, tipe_a, tipe_b));
        }

        if (!listPertanyaan.isEmpty()) {
            tampilkanPertanyaan(currentIndex);
        }

        rs.close(); ps.close();
    } catch (Exception e) {
        System.out.println("Gagal memuat pertanyaan: " + e.getMessage());
    }
}

public void tampilkanPertanyaan(int index) {
    if (index >= 0 && index < listPertanyaan.size()) {
        Pertanyaan p = listPertanyaan.get(index);
        kotakPertanyaan.setText(index+1+". "+p.pertanyaan);
        btnA.setText(p.pilihan_a);
        btnB.setText(p.pilihan_b);
    }
}

public void ToggleBtn() {
    btnNext.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            if (currentIndex < listPertanyaan.size() - 1) {
                currentIndex++;
                tampilkanPertanyaan(currentIndex);
            }
        }
    });

    btnPrev.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            if (currentIndex >= 0) {
                currentIndex--;
                tampilkanPertanyaan(currentIndex);
            }
            if (currentIndex+1 <= 0) {
                jPanel1.removeAll();
                jPanel1.add(new menu().getJPanel1());
                jPanel1.repaint();
                jPanel1.revalidate();
            }
        }
    });

}

public void simpanJawaban(String tipeJawaban) {
    String pertanyaanId = listPertanyaan.get(currentIndex).id;
    String jawabanText = (tipeJawaban.equals(listPertanyaan.get(currentIndex).tipe_a)) ? listPertanyaan.get(currentIndex).pilihan_a : listPertanyaan.get(currentIndex).pilihan_b;
    String userId = String.valueOf(loginSession.id); 

    boolean sudahAda = false;
    for (Jawaban j : jawabanPengguna) {
        if (j.idPertanyaan.equals(pertanyaanId)) {
            j.jawaban = jawabanText;
            j.tipe = tipeJawaban;
            sudahAda = true;
            break;
        }
    }

    if (!sudahAda) {
        jawabanPengguna.add(new Jawaban(userId, pertanyaanId, jawabanText, tipeJawaban));
    }
}


public void lanjutkan() {
    if (currentIndex < listPertanyaan.size() - 1) {
        currentIndex++;
        tampilkanPertanyaan(currentIndex);
    } else {
        tampilkanHasil();
    }
}

public void tampilkanHasil() {
    StringBuilder hasil = new StringBuilder();
    hasil.append("HASIL JAWABAN:\n\n");

    for (Jawaban j : jawabanPengguna) {
        hasil.append("Pertanyaan ID ").append(j.idPertanyaan).append(": Jawaban ").append(j.tipe).append("\n");
    }

    JOptionPane.showMessageDialog(this, hasil.toString(), "Hasil Jawaban", JOptionPane.INFORMATION_MESSAGE);
    simpanKeDatabase();
}


public void pilihanBtn() {
    btnA.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            if (currentIndex >= 0 && currentIndex < listPertanyaan.size()) {
                Pertanyaan p = listPertanyaan.get(currentIndex);
                kotakPertanyaan.setText(p.pertanyaan);
                btnA.setText(p.pilihan_a);
                btnB.setText(p.pilihan_b);
                simpanJawaban(p.tipe_a);
        }
            lanjutkan();
        }
    });

    btnB.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            if (currentIndex >= 0 && currentIndex < listPertanyaan.size()) {
                Pertanyaan p = listPertanyaan.get(currentIndex);
                kotakPertanyaan.setText(p.pertanyaan);
                btnA.setText(p.pilihan_a);
                btnB.setText(p.pilihan_b);
                simpanJawaban(p.tipe_b);
        }
            lanjutkan();
        }
    });
}


class Jawaban {
    String userId;
    String idPertanyaan;
    String jawaban;
    String tipe;

    public Jawaban(String id, String idPertanyaan, String jawaban, String tipe) {
        this.userId = id;
        this.idPertanyaan = idPertanyaan;
        this.jawaban = jawaban;
        this.tipe = tipe;
    }

}

public void simpanKeDatabase() {
    String sql = "INSERT INTO user_jawaban (user_id, pertanyaan_id, jawaban, tipe_hasil) " +
                 "VALUES (?, ?, ?, ?) " +
                 "ON DUPLICATE KEY UPDATE jawaban = VALUES(jawaban), tipe_hasil = VALUES(tipe_hasil)";

    try {
        if (loginSession.id == 0 ) {
            JOptionPane.showMessageDialog(null, "lakukan login terlebih dahulu!");
        }  else {
            
            PreparedStatement ps = conn.prepareStatement(sql);

            for (Jawaban j : jawabanPengguna) {
                ps.setString(1, j.userId);
                ps.setString(2, j.idPertanyaan);
                ps.setString(3, j.jawaban);
                ps.setString(4, j.tipe);
                ps.addBatch();
            }

            ps.executeBatch();
            JOptionPane.showMessageDialog(null, "Jawaban berhasil disimpan ke database.");
            jPanel1.removeAll();
            jPanel1.add(new hasilTes());
            jPanel1.repaint();
            jPanel1.revalidate();
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Gagal menyimpan jawaban: " + e.getMessage());
    }
}


    /**
     * Creates new form menuPertanyaan
     */

    /**
     * Creates new form tesMBTI
     */
    public tesMBTI() {
        initComponents();
        loadPertanyaan();
        ToggleBtn();
        pilihanBtn();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        btnB = new custom.RoundedButton();
        btnA = new custom.RoundedButton();
        roundedPanel1 = new custom.RoundedPanel();
        kotakPertanyaan = new javax.swing.JLabel();
        btnPrev = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();

        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(242, 242, 242));

        jPanel5.setBackground(new java.awt.Color(242, 242, 242));

        btnB.setText("Jawaban B");
        btnB.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        btnB.setHoverBackgroundColor(new java.awt.Color(103, 132, 100));
        btnB.setNormalBackgroundColor(new java.awt.Color(42, 101, 63));

        btnA.setText("Jawaban A");
        btnA.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        btnA.setHoverBackgroundColor(new java.awt.Color(103, 132, 100));
        btnA.setNormalBackgroundColor(new java.awt.Color(42, 101, 63));

        roundedPanel1.setBackground(new java.awt.Color(103, 132, 100));

        kotakPertanyaan.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        kotakPertanyaan.setForeground(new java.awt.Color(255, 255, 255));
        kotakPertanyaan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        kotakPertanyaan.setText("Pertanyaan");

        javax.swing.GroupLayout roundedPanel1Layout = new javax.swing.GroupLayout(roundedPanel1);
        roundedPanel1.setLayout(roundedPanel1Layout);
        roundedPanel1Layout.setHorizontalGroup(
            roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundedPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(kotakPertanyaan, javax.swing.GroupLayout.DEFAULT_SIZE, 495, Short.MAX_VALUE)
                .addContainerGap())
        );
        roundedPanel1Layout.setVerticalGroup(
            roundedPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundedPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(kotakPertanyaan, javax.swing.GroupLayout.DEFAULT_SIZE, 109, Short.MAX_VALUE)
                .addContainerGap())
        );

        btnPrev.setBackground(new java.awt.Color(103, 132, 100));
        btnPrev.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnPrev.setForeground(new java.awt.Color(255, 255, 255));
        btnPrev.setText("<<");
        btnPrev.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnPrevMouseClicked(evt);
            }
        });

        btnNext.setBackground(new java.awt.Color(103, 132, 100));
        btnNext.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnNext.setForeground(new java.awt.Color(255, 255, 255));
        btnNext.setText(">>");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnPrev, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 577, Short.MAX_VALUE)
                .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addGap(168, 168, 168)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnB, javax.swing.GroupLayout.DEFAULT_SIZE, 515, Short.MAX_VALUE)
                    .addComponent(btnA, javax.swing.GroupLayout.DEFAULT_SIZE, 515, Short.MAX_VALUE)
                    .addComponent(roundedPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(142, 142, 142))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(67, 67, 67)
                .addComponent(roundedPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnA, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnB, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 159, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPrev, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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

    private void btnPrevMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPrevMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPrevMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private custom.RoundedButton btnA;
    private custom.RoundedButton btnB;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JLabel kotakPertanyaan;
    private custom.RoundedPanel roundedPanel1;
    // End of variables declaration//GEN-END:variables
}

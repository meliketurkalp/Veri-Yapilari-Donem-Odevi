package tr.edu.inonubm.studyapp.gui;

import javax.swing.*;
import tr.edu.inonubm.studyapp.service.UygulamaServisleri;

/** Yeni kullanıcı kaydı. Doğrulama ve kayıt işini Diyar'ın KullaniciServisi yapar. */
public class KayitEkrani extends JFrame {

    private JTextField txtKullaniciAdi, txtAd, txtSoyad, txtOkul, txtSinif;
    private JPasswordField txtSifre;
    private JComboBox<String> cmbRol;

    public KayitEkrani() {
        setTitle("METADS - Yeni Kullanıcı Kaydı");
        setSize(420, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(null);

        txtKullaniciAdi = new JTextField();
        txtSifre = new JPasswordField();
        cmbRol = new JComboBox<>(new String[] { "Öğrenci", "Yönetici" });
        txtAd = new JTextField();
        txtSoyad = new JTextField();
        txtOkul = new JTextField();
        txtSinif = new JTextField();

        satir("Kullanıcı Adı:", txtKullaniciAdi, 30);
        satir("Şifre:", txtSifre, 75);
        satir("Rol:", cmbRol, 120);
        satir("Ad:", txtAd, 165);
        satir("Soyad:", txtSoyad, 210);
        satir("Okul / Bölüm:", txtOkul, 255);
        satir("Sınıf (sayı):", txtSinif, 300);

        // Yönetici seçilirse öğrenci bilgileri kapanır
        cmbRol.addActionListener(e -> {
            boolean ogrenci = "Öğrenci".equals(cmbRol.getSelectedItem());
            for (JTextField f : new JTextField[] { txtAd, txtSoyad, txtOkul, txtSinif }) {
                f.setEnabled(ogrenci);
            }
        });

        JButton btnKayitOl = new JButton("Kayıt Ol");
        btnKayitOl.setBounds(160, 360, 170, 34);
        getContentPane().add(btnKayitOl);
        btnKayitOl.addActionListener(e -> kayitOl());
    }

    private void satir(String yazi, JComponent alan, int y) {
        JLabel l = new JLabel(yazi);
        l.setBounds(40, y, 110, 28);
        getContentPane().add(l);
        alan.setBounds(160, y, 190, 28);
        getContentPane().add(alan);
    }

    private void kayitOl() {
        String kAdi = txtKullaniciAdi.getText().trim();
        String sifre = new String(txtSifre.getPassword()).trim();
        String rol = (String) cmbRol.getSelectedItem();
        boolean ogrenci = "Öğrenci".equals(rol);

        if (kAdi.isEmpty() || sifre.isEmpty()) {
            hata("Kullanıcı adı ve şifre boş bırakılamaz!");
            return;
        }

        String ad = txtAd.getText().trim();
        String soyad = txtSoyad.getText().trim();
        String okul = txtOkul.getText().trim();
        int sinif = 1;
        if (ogrenci) {
            try {
                sinif = Integer.parseInt(txtSinif.getText().trim());
            } catch (NumberFormatException ex) {
                hata("Sınıf bir sayı olmalıdır (örn. 2).");
                return;
            }
        } else {
            // Yöneticiden öğrenci bilgisi istenmez
            ad = kAdi;
            soyad = "Yönetici";
            okul = "Yönetim";
        }

        try {
            UygulamaServisleri.getir().kullaniciServisi().kayitOl(kAdi, ad, soyad, okul, sinif, sifre, rol);
        } catch (IllegalArgumentException ex) {
            hata(ex.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(this, "Kayıt başarıyla oluşturuldu: " + kAdi);
        dispose();
    }

    private void hata(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KayitEkrani().setVisible(true));
    }
}

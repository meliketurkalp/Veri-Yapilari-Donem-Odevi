package tr.edu.inonubm.studyapp.gui;

import javax.swing.*;
import tr.edu.inonubm.studyapp.service.UygulamaServisleri;

/** Yeni kullanıcı kaydı. Doğrulama ve kayıt işini Diyar'ın KullaniciServisi yapar. */
public class KayitEkrani extends JFrame {

    private JTextField txtKullaniciAdi, txtAd, txtSoyad, txtOkul;
    private JPasswordField txtSifre;
    private JComboBox<String> cmbRol, cmbSinif;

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
        cmbSinif = new JComboBox<>(new String[] { "1", "2", "3", "4" });

        GirisDogrulama.sinirla(txtKullaniciAdi, GirisDogrulama.MAX_KULLANICI_ADI);
        GirisDogrulama.sinirla(txtAd, GirisDogrulama.MAX_AD);
        GirisDogrulama.sinirla(txtSoyad, GirisDogrulama.MAX_AD);
        GirisDogrulama.sinirla(txtOkul, GirisDogrulama.MAX_BOLUM);

        satir("Kullanıcı Adı:", txtKullaniciAdi, 30);
        satir("Şifre:", txtSifre, 75);
        satir("Rol:", cmbRol, 120);
        satir("Ad:", txtAd, 165);
        satir("Soyad:", txtSoyad, 210);
        satir("Okul / Bölüm:", txtOkul, 255);
        satir("Sınıf (1-4):", cmbSinif, 300);

        // Yönetici seçilirse öğrenci bilgileri kapanır
        cmbRol.addActionListener(e -> {
            boolean ogrenci = "Öğrenci".equals(cmbRol.getSelectedItem());
            for (JComponent f : new JComponent[] { txtAd, txtSoyad, txtOkul, cmbSinif }) {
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
        String rol = (String) cmbRol.getSelectedItem();
        boolean ogrenci = "Öğrenci".equals(rol);
        String sifre = new String(txtSifre.getPassword());

        try {
            String kAdi = GirisDogrulama.metin("Kullanıcı adı", txtKullaniciAdi.getText(),
                    GirisDogrulama.MAX_KULLANICI_ADI, true);
            if (kAdi.length() < 3) throw new IllegalArgumentException("Kullanıcı adı en az 3 karakter olmalıdır.");
            if (sifre.trim().length() < GirisDogrulama.MIN_SIFRE || sifre.length() > GirisDogrulama.MAX_SIFRE) {
                throw new IllegalArgumentException("Şifre " + GirisDogrulama.MIN_SIFRE + " ile "
                        + GirisDogrulama.MAX_SIFRE + " karakter arasında olmalıdır.");
            }

            String ad = kAdi, soyad = "Yönetici", okul = "Yönetim";
            int sinif = 1;
            if (ogrenci) {
                ad = GirisDogrulama.metin("Ad", txtAd.getText(), GirisDogrulama.MAX_AD, true);
                soyad = GirisDogrulama.metin("Soyad", txtSoyad.getText(), GirisDogrulama.MAX_AD, true);
                okul = GirisDogrulama.metin("Okul / Bölüm", txtOkul.getText(), GirisDogrulama.MAX_BOLUM, true);
                sinif = Integer.parseInt((String) cmbSinif.getSelectedItem());
            }
            UygulamaServisleri.getir().kullaniciServisi().kayitOl(kAdi, ad, soyad, okul, sinif, sifre.trim(), rol);
            JOptionPane.showMessageDialog(this, "Kayıt başarıyla oluşturuldu: " + kAdi);
            dispose();
        } catch (IllegalArgumentException ex) {
            hata(ex.getMessage());
        }
    }

    private void hata(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KayitEkrani().setVisible(true));
    }
}

package tr.edu.inonubm.studyapp.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import tr.edu.inonubm.studyapp.model.Kullanici;
import tr.edu.inonubm.studyapp.service.KullaniciServisi;
import tr.edu.inonubm.studyapp.service.UygulamaServisleri;

public class GirisEkrani {

    // Tüm ekranlarda ortak kullanılan renk ve fontlar
    static final Color LACIVERT = new Color(33, 47, 90);
    static final Color MAVI = new Color(52, 120, 246);
    static final Color ARKAPLAN = new Color(245, 246, 250);
    static final Color GRI_YAZI = new Color(70, 75, 90);
    static final Font BASLIK = new Font("Segoe UI", Font.BOLD, 26);
    static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font KALIN = new Font("Segoe UI", Font.BOLD, 13);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame jf = new JFrame("METADS - Giriş");
            jf.setSize(450, 540);
            jf.setLocationRelativeTo(null); // ekranın ortasında aç
            jf.setResizable(false);
            jf.getContentPane().setLayout(null);
            jf.getContentPane().setBackground(ARKAPLAN);

            // Üst başlık bandı
            jf.getContentPane().add(ustPanel("Hedef Takip Sistemi"));

            // Kullanıcı adı
            jf.getContentPane().add(etiket("Kullanıcı Adı", 60, 160));
            JTextField text1 = new JTextField();
            text1.setBounds(60, 185, 330, 36);
            alanStili(text1);
            jf.getContentPane().add(text1);

            // Şifre
            jf.getContentPane().add(etiket("Şifre", 60, 235));
            JPasswordField text2 = new JPasswordField();
            text2.setBounds(60, 260, 330, 36);
            alanStili(text2);
            jf.getContentPane().add(text2);

            // Şifreyi göster
            JCheckBox chk = new JCheckBox("Şifreyi göster");
            chk.setBounds(60, 302, 180, 22);
            chk.setFont(NORMAL);
            chk.setBackground(ARKAPLAN);
            chk.setFocusPainted(false);
            chk.addActionListener(e -> text2.setEchoChar(chk.isSelected() ? (char) 0 : '\u2022'));
            jf.getContentPane().add(chk);

            // Şifremi unuttum
            JButton btnUnuttum = new JButton("Şifremi unuttum");
            btnUnuttum.setBounds(250, 300, 140, 26);
            btnUnuttum.setFont(NORMAL);
            btnUnuttum.setForeground(MAVI);
            btnUnuttum.setContentAreaFilled(false);
            btnUnuttum.setBorderPainted(false);
            btnUnuttum.setFocusPainted(false);
            btnUnuttum.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnUnuttum.addActionListener(e -> new SifreSifirlaEkrani(jf).setVisible(true));
            jf.getContentPane().add(btnUnuttum);

            // Giriş butonu
            JButton btnGiris = new JButton("GİRİŞ YAP");
            btnGiris.setBounds(60, 340, 330, 42);
            butonStili(btnGiris, MAVI, Color.WHITE);
            jf.getContentPane().add(btnGiris);

            // Kayıt bölümü
            JLabel lblHesap = new JLabel("Hesabın yok mu?", SwingConstants.CENTER);
            lblHesap.setBounds(60, 405, 330, 20);
            lblHesap.setFont(NORMAL);
            lblHesap.setForeground(GRI_YAZI);
            jf.getContentPane().add(lblHesap);

            JButton btnKayit = new JButton("KAYIT OL");
            btnKayit.setBounds(60, 430, 330, 42);
            butonStili(btnKayit, Color.WHITE, MAVI);
            btnKayit.setBorderPainted(true);
            btnKayit.setBorder(BorderFactory.createLineBorder(MAVI, 2));
            jf.getContentPane().add(btnKayit);

            // Enter tuşuyla giriş
            jf.getRootPane().setDefaultButton(btnGiris);

            // KAYIT OL: kayıt ekranını açar
            btnKayit.addActionListener(e -> new KayitEkrani().setVisible(true));

            // GİRİŞ: dosyadan kontrol eder, ana ekranı açar
            btnGiris.addActionListener(e -> {
                String kullaniciAdi = text1.getText().trim();
                String sifre = new String(text2.getPassword()).trim();

                if (kullaniciAdi.isEmpty() || sifre.isEmpty()) {
                    JOptionPane.showMessageDialog(jf, "Kullanıcı adı ve şifre boş bırakılamaz!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String rol = girisKontrol(kullaniciAdi, sifre);

                if (rol == null) {
                    JOptionPane.showMessageDialog(jf, "Kullanıcı adı veya şifre hatalı!", "Hata", JOptionPane.ERROR_MESSAGE);
                    text2.setText("");
                    return;
                }

                jf.dispose(); // giriş ekranını kapat
                // Kayıtlı yazım şekliyle (büyük/küçük harf) devam et
                String kayitliAd = UygulamaServisleri.getir().kullaniciBul(kullaniciAdi).getKullaniciAdi();
                new AnaEkran(kayitliAd, rol).setVisible(true);
            });

            jf.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            jf.setVisible(true);
        });
    }

    // Giriş kontrolünü Diyar'ın KullaniciServisi yapar (şifre özetle karşılaştırılır). Rolü döndürür.
    private static String girisKontrol(String kAdi, String sifre) {
        KullaniciServisi servis = UygulamaServisleri.getir().kullaniciServisi();
        Kullanici k = servis.girisYap(kAdi, sifre);
        if (k == null) return null;
        // Kullanıcı adı büyük/küçük harfe duyarlıdır: "Ali" ile "ali" aynı hesap sayılmaz
        if (!kAdi.equals(k.getKullaniciAdi())) return null;
        return servis.yoneticiMi(k) ? "Yönetici" : "Öğrenci";
    }

    // ---- Ortak görünüm metotları (AnaEkran ve KayitEkrani da kullanıyor) ----

    static JPanel ustPanel(String altYazi) {
        JPanel ust = new JPanel(null);
        ust.setBackground(LACIVERT);
        ust.setBounds(0, 0, 450, 130);

        JLabel baslik = new JLabel("METADS", SwingConstants.CENTER);
        baslik.setFont(BASLIK);
        baslik.setForeground(Color.WHITE);
        baslik.setBounds(0, 30, 450, 40);
        ust.add(baslik);

        JLabel alt = new JLabel(altYazi, SwingConstants.CENTER);
        alt.setFont(NORMAL);
        alt.setForeground(new Color(190, 200, 230));
        alt.setBounds(0, 72, 450, 25);
        ust.add(alt);
        return ust;
    }

    static JLabel etiket(String metin, int x, int y) {
        JLabel l = new JLabel(metin);
        l.setFont(KALIN);
        l.setForeground(GRI_YAZI);
        l.setBounds(x, y, 330, 20);
        return l;
    }

    static void alanStili(JTextField f) {
        f.setFont(NORMAL);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 215)),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
    }

    static void butonStili(JButton b, Color arka, Color yazi) {
        b.setFont(KALIN);
        b.setBackground(arka);
        b.setForeground(yazi);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
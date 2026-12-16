package tr.edu.inonubm.studyapp.gui;

import java.awt.Color;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import tr.edu.inonubm.studyapp.service.UygulamaServisleri;

/** Şifremi unuttum: kullanıcı adı, ad ve soyad kayıtla eşleşirse yeni şifre belirlenir. */
@SuppressWarnings("serial")
public class SifreSifirlaEkrani extends JDialog {

    private final JTextField txtKullanici = new JTextField();
    private final JTextField txtAd = new JTextField();
    private final JTextField txtSoyad = new JTextField();
    private final JPasswordField txtYeni = new JPasswordField();
    private final JPasswordField txtTekrar = new JPasswordField();

    public SifreSifirlaEkrani(JFrame ebeveyn) {
        super(ebeveyn, "METADS - Şifremi Unuttum", true);
        setSize(440, 470);
        setLocationRelativeTo(ebeveyn);
        setResizable(false);
        getContentPane().setLayout(null);
        getContentPane().setBackground(GirisEkrani.ARKAPLAN);

        JLabel not = new JLabel("<html>Kayıtta girdiğin kullanıcı adı, ad ve soyadı yaz.<br>"
                + "Yönetici hesaplarında Ad = kullanıcı adı, Soyad = Yönetici.<br>"
                + "Eski hesaplarda Soyad = Bilinmiyor olabilir.</html>");
        not.setFont(GirisEkrani.NORMAL);
        not.setForeground(GirisEkrani.GRI_YAZI);
        not.setBounds(30, 15, 380, 64);
        getContentPane().add(not);

        satir("Kullanıcı adı:", txtKullanici, 90);
        satir("Ad:", txtAd, 135);
        satir("Soyad:", txtSoyad, 180);
        satir("Yeni şifre:", txtYeni, 225);
        satir("Yeni şifre (tekrar):", txtTekrar, 270);
        GirisDogrulama.sinirla(txtKullanici, GirisDogrulama.MAX_KULLANICI_ADI);
        GirisDogrulama.sinirla(txtAd, GirisDogrulama.MAX_AD);
        GirisDogrulama.sinirla(txtSoyad, GirisDogrulama.MAX_AD);

        JButton btn = new JButton("ŞİFREYİ YENİLE");
        GirisEkrani.butonStili(btn, GirisEkrani.MAVI, Color.WHITE);
        btn.setBounds(30, 335, 370, 42);
        btn.addActionListener(e -> sifirla());
        getContentPane().add(btn);
        getRootPane().setDefaultButton(btn);
    }

    private void satir(String yazi, javax.swing.JComponent alan, int y) {
        JLabel l = new JLabel(yazi);
        l.setFont(GirisEkrani.KALIN);
        l.setBounds(30, y, 150, 30);
        getContentPane().add(l);
        alan.setBounds(190, y, 210, 30);
        getContentPane().add(alan);
    }

    private void sifirla() {
        String yeni = new String(txtYeni.getPassword());
        String tekrar = new String(txtTekrar.getPassword());
        try {
            if (yeni.length() < GirisDogrulama.MIN_SIFRE || yeni.length() > GirisDogrulama.MAX_SIFRE) {
                throw new IllegalArgumentException("Şifre " + GirisDogrulama.MIN_SIFRE + " ile "
                        + GirisDogrulama.MAX_SIFRE + " karakter arasında olmalıdır.");
            }
            if (!yeni.equals(tekrar)) throw new IllegalArgumentException("Yeni şifreler aynı değil.");
            UygulamaServisleri.getir().sifreSifirla(txtKullanici.getText(), txtAd.getText(),
                    txtSoyad.getText(), yeni);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Şifren yenilendi. Yeni şifrenle giriş yapabilirsin.");
        dispose();
    }
}

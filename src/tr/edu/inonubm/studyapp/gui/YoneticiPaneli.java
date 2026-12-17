package tr.edu.inonubm.studyapp.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.model.Kullanici;
import tr.edu.inonubm.studyapp.service.UygulamaServisleri;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;

/** Yönetici paneli: haftalık başarıya göre öğrenci sıralaması ve tebrik mesajı. */
@SuppressWarnings("serial")
public class YoneticiPaneli extends JDialog {

    /** Tablodaki bir öğrencinin haftalık sonucu. */
    private static class Sonuc {
        int id;
        String kullanici;
        String adSoyad = "-";
        String okulSinif = "-";
        int toplam, biten, yuzde;
        int tamamlanan, ertelenen, yapilmayan; // ders sayıları
    }

    private final String yoneticiAdi;
    private final CiftYonluBagliListe<CalismaPlani> planlar;
    private final GorevDurumDeposu durumlar = new GorevDurumDeposu();
    private final UygulamaServisleri servisler = UygulamaServisleri.getir();
    private LocalDate haftaBasi = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    private JLabel lblHafta, lblCalisan;
    private DefaultTableModel model;
    private JTable tablo;
    private JTextField txtMesaj;

    public YoneticiPaneli(JFrame ebeveyn, String yoneticiAdi, CiftYonluBagliListe<CalismaPlani> planlar) {
        super(ebeveyn, "METADS - Yönetici Paneli", true);
        this.yoneticiAdi = yoneticiAdi;
        this.planlar = planlar;

        setSize(1180, 640);
        setLocationRelativeTo(ebeveyn);
        getContentPane().setBackground(GirisEkrani.ARKAPLAN);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(ustAlan(), BorderLayout.NORTH);
        getContentPane().add(ortaAlan(), BorderLayout.CENTER);
        getContentPane().add(altAlan(), BorderLayout.SOUTH);

        yenile();
    }

    // ---------- ARAYÜZ ----------

    private JPanel ustAlan() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(GirisEkrani.LACIVERT);
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel baslik = new JLabel("Yönetici Paneli  |  Haftalık Sıralama");
        baslik.setFont(GirisEkrani.BASLIK.deriveFont(20f));
        baslik.setForeground(Color.WHITE);
        lblCalisan = new JLabel(" ");
        lblCalisan.setFont(GirisEkrani.NORMAL);
        lblCalisan.setForeground(new Color(190, 200, 230));
        JPanel sol = new JPanel(new BorderLayout(0, 4));
        sol.setOpaque(false);
        sol.add(baslik, BorderLayout.NORTH);
        sol.add(lblCalisan, BorderLayout.SOUTH);
        p.add(sol, BorderLayout.WEST);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sag.setOpaque(false);
        JButton onceki = kucukButon("<");
        onceki.addActionListener(e -> { haftaBasi = haftaBasi.minusWeeks(1); yenile(); });
        JButton sonraki = kucukButon(">");
        sonraki.addActionListener(e -> { haftaBasi = haftaBasi.plusWeeks(1); yenile(); });
        lblHafta = new JLabel("", SwingConstants.CENTER);
        lblHafta.setFont(GirisEkrani.KALIN);
        lblHafta.setForeground(Color.WHITE);
        lblHafta.setPreferredSize(new Dimension(220, 30));
        sag.add(onceki);
        sag.add(lblHafta);
        sag.add(sonraki);
        JButton don = new JButton("ANA SAYFAYA DÖN");
        GirisEkrani.butonStili(don, Color.WHITE, GirisEkrani.LACIVERT);
        don.setPreferredSize(new Dimension(170, 30));
        don.addActionListener(e -> dispose());
        sag.add(don);
        p.add(sag, BorderLayout.EAST);
        return p;
    }

    private JPanel ortaAlan() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        model = new DefaultTableModel(new String[] { "Sıra", "Kullanıcı", "Ad Soyad", "Okul / Sınıf",
                "Tamamlanan (dk)", "Toplam (dk)", "Başarı",
                "Tamamlanan", "Ertelenen", "Yapılmayan" }, 0) {
            @Override
            public boolean isCellEditable(int satir, int kolon) { return false; }
        };
        tablo = new JTable(model);
        tablo.setRowHeight(30);
        tablo.setFont(GirisEkrani.NORMAL);
        tablo.getTableHeader().setFont(GirisEkrani.KALIN);
        tablo.setSelectionBackground(GirisEkrani.MAVI);
        tablo.setSelectionForeground(Color.WHITE);
        tablo.getColumnModel().getColumn(0).setMaxWidth(60);
        p.add(new JScrollPane(tablo), BorderLayout.CENTER);
        return p;
    }

    private JPanel altAlan() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(5, 20, 18, 20));

        JLabel l = new JLabel("Tebrik mesajı:");
        l.setFont(GirisEkrani.KALIN);
        p.add(l, BorderLayout.WEST);

        txtMesaj = new JTextField("Tebrikler! Bu hafta harika çalıştın, böyle devam!");
        GirisEkrani.alanStili(txtMesaj);
        txtMesaj.setPreferredSize(new Dimension(100, 36));
        p.add(txtMesaj, BorderLayout.CENTER);

        JButton gonder = new JButton("TEBRİK GÖNDER");
        GirisEkrani.butonStili(gonder, new Color(40, 160, 100), Color.WHITE);
        gonder.setPreferredSize(new Dimension(170, 36));
        gonder.addActionListener(e -> mesajGonder());
        JButton sil = new JButton("KULLANICIYI SİL");
        GirisEkrani.butonStili(sil, new Color(200, 60, 60), Color.WHITE);
        sil.setPreferredSize(new Dimension(170, 36));
        sil.addActionListener(e -> kullaniciSil());
        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonlar.setOpaque(false);
        butonlar.add(gonder);
        butonlar.add(sil);
        p.add(butonlar, BorderLayout.EAST);
        return p;
    }

    private JButton kucukButon(String yazi) {
        JButton b = new JButton(yazi);
        GirisEkrani.butonStili(b, Color.WHITE, GirisEkrani.LACIVERT);
        b.setPreferredSize(new Dimension(46, 30));
        return b;
    }

    // ---------- HESAPLAMA ----------

    private void yenile() {
        LocalDate haftaSonu = haftaBasi.plusDays(6);
        lblHafta.setText(haftaBasi + "  /  " + haftaSonu);

        List<Sonuc> ogrenciler = ogrencileriYukle();
        Map<Integer, Sonuc> idHaritasi = new HashMap<>();
        for (Sonuc s : ogrenciler) idHaritasi.put(s.id, s);

        for (CalismaPlani p : planlar.listele()) {
            Sonuc s = idHaritasi.get(p.getKullaniciId());
            if (s == null) continue;
            LocalDate t = p.getPlanTarihi();
            if (t.isBefore(haftaBasi) || t.isAfter(haftaSonu)) continue;
            String d = durumlar.al(p.getPlanId());
            if (d.equals("ERTELENDI")) {
                s.ertelenen++; // sayılır ama toplam süreye eklenmez (kopyası zaten ekleniyor)
                continue;
            }
            if (d.equals("TAMAMLANDI")) s.tamamlanan++;
            else if (t.isBefore(LocalDate.now())) s.yapilmayan++;
            s.toplam += p.getHedefSureDakika();
        }
        for (Sonuc s : ogrenciler) {
            // Tamamlanan süre: Diyar'ın HesaplamaMotoru haftalık çalışma kayıtları toplamı
            s.biten = Math.min(s.toplam, servisler.hesaplama().haftalikToplamDakika(s.id, haftaBasi));
            s.yuzde = s.toplam == 0 ? 0 : (int) (s.biten * 100L / s.toplam);
        }

        birlestirmeSirala(ogrenciler);

        int[] sayilar = servisler.hesaplama().calisanKisiSayisi(LocalDate.now(), servisler.kullanicilar());
        lblCalisan.setText("Bugün çalışan: " + sayilar[0] + " / " + sayilar[1] + " öğrenci");

        model.setRowCount(0);
        int sira = 1;
        for (Sonuc s : ogrenciler) {
            model.addRow(new Object[] { sira++, s.kullanici, s.adSoyad, s.okulSinif,
                    s.biten, s.toplam, "%" + s.yuzde,
                    s.tamamlanan, s.ertelenen, s.yapilmayan });
        }
    }

    /** Kullanıcı listesindeki öğrencileri (rol KULLANICI) sonuç satırlarına çevirir. */
    private List<Sonuc> ogrencileriYukle() {
        List<Sonuc> liste = new ArrayList<>();
        for (Kullanici k : servisler.kullanicilar().listele()) {
            if (servisler.kullaniciServisi().yoneticiMi(k)) continue;
            Sonuc s = new Sonuc();
            s.id = k.getKullaniciId();
            s.kullanici = k.getKullaniciAdi();
            s.adSoyad = k.getAd() + " " + k.getSoyad();
            s.okulSinif = k.getBolum() + " / " + k.getSinif() + ". sınıf";
            liste.add(s);
        }
        return liste;
    }

    // ---------- SIRALAMA (merge sort) ----------

    /** Önce başarı yüzdesi (yüksek önce), eşitse tamamlanan dakika, o da eşitse kullanıcı adı. */
    private static int karsilastir(Sonuc a, Sonuc b) {
        if (a.yuzde != b.yuzde) return b.yuzde - a.yuzde;
        if (a.biten != b.biten) return b.biten - a.biten;
        return a.kullanici.compareToIgnoreCase(b.kullanici);
    }

    /** Birleştirme sıralaması: O(n log n). */
    private static void birlestirmeSirala(List<Sonuc> liste) {
        if (liste.size() < 2) return;
        int orta = liste.size() / 2;
        List<Sonuc> sol = new ArrayList<>(liste.subList(0, orta));
        List<Sonuc> sag = new ArrayList<>(liste.subList(orta, liste.size()));
        birlestirmeSirala(sol);
        birlestirmeSirala(sag);

        int i = 0, j = 0, k = 0;
        while (i < sol.size() && j < sag.size()) {
            if (karsilastir(sol.get(i), sag.get(j)) <= 0) liste.set(k++, sol.get(i++));
            else liste.set(k++, sag.get(j++));
        }
        while (i < sol.size()) liste.set(k++, sol.get(i++));
        while (j < sag.size()) liste.set(k++, sag.get(j++));
    }

    // ---------- MESAJ ----------

    private void mesajGonder() {
        int satir = tablo.getSelectedRow();
        if (satir < 0) {
            JOptionPane.showMessageDialog(this, "Önce listeden bir öğrenci seçin.", "Uyarı",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String metin = txtMesaj.getText().trim();
        if (metin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mesaj boş olamaz.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String alici = (String) model.getValueAt(satir, 1);
        try {
            MesajDeposu.gonder(alici, yoneticiAdi, metin);
            JOptionPane.showMessageDialog(this, alici + " kullanıcısına tebrik mesajı gönderildi.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Mesaj gönderilemedi: " + e.getMessage(), "Hata",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- KULLANICI SİLME ----------

    /** Seçili kullanıcıyı, planlarını ve çalışma kayıtlarını siler (UygulamaServisleri üzerinden). */
    private void kullaniciSil() {
        int secili = tablo.getSelectedRow();
        if (secili < 0) {
            JOptionPane.showMessageDialog(this, "Önce listeden bir kullanıcı seçin.", "Uyarı",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String kullanici = (String) model.getValueAt(secili, 1);
        int onay = JOptionPane.showConfirmDialog(this,
                kullanici + " kullanıcısı ve tüm planları silinsin mi?", "Silme onayı",
                JOptionPane.YES_NO_OPTION);
        if (onay != JOptionPane.YES_OPTION) return;

        Kullanici k = servisler.kullaniciBul(kullanici);
        if (k != null && servisler.kullaniciSil(k.getKullaniciId())) {
            yenile();
            JOptionPane.showMessageDialog(this, kullanici + " silindi.");
        }
    }
}

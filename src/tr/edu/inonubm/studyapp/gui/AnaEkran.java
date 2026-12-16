package tr.edu.inonubm.studyapp.gui;

import java.awt.BorderLayout;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.model.Kullanici;
import tr.edu.inonubm.studyapp.service.AramaSiralamaMotoru;
import tr.edu.inonubm.studyapp.service.CalismaSirasiServisi;
import tr.edu.inonubm.studyapp.service.PlanServisi;
import tr.edu.inonubm.studyapp.service.UygulamaServisleri;
import tr.edu.inonubm.studyapp.structure.KimlikIsimTablosu;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;

/** Giriş sonrası açılan ana ekran: çalışma planlarını listeler, ekler, günceller, siler, arar, sıralar. */
@SuppressWarnings("serial")
public class AnaEkran extends JFrame {

    private final String kullaniciAdi;
    private final boolean yonetici;
    private final int kullaniciId;
    private final UygulamaServisleri servisler = UygulamaServisleri.getir();
    // Tüm ekranlar aynı ortak plan listesini kullanır (açılışta bir kere yüklenir)
    private final CiftYonluBagliListe<CalismaPlani> planlar = servisler.planlar();
    // Plan ekleme/güncelleme/silme işlemleri doğrudan listeye değil, Melike'nin servisine gider
    private final PlanServisi planServisi = servisler.planServisi();

    private DefaultTableModel tabloModeli;
    private JTable tablo;
    private JTextField txtAra, txtDers, txtKonu, txtSure, txtTarih, txtAciklama;
    private JComboBox<String> cmbSirala;

    public AnaEkran(String kullaniciAdi, String rol) {
        this.kullaniciAdi = kullaniciAdi;
        this.yonetici = "Yönetici".equals(rol);
        this.kullaniciId = kullaniciIdBul(kullaniciAdi);
        // Kayıt sistemi gelmeden önce ✔ yapılmış görevler için çalışma kaydı oluştur (bir kere)
        GorevDurumDeposu durumlar = new GorevDurumDeposu();
        servisler.tamamlanmisPlanlariKayitla(id -> "TAMAMLANDI".equals(durumlar.al(id)));

        setTitle("METADS - Çalışma Planları");
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                int c = JOptionPane.showConfirmDialog(AnaEkran.this,
                        "Uygulamadan çıkmak istediğinize emin misiniz?", "Çıkış", JOptionPane.YES_NO_OPTION);
                if (c == JOptionPane.YES_OPTION) System.exit(0);
            }
        });
        getContentPane().setBackground(GirisEkrani.ARKAPLAN);
        getContentPane().setLayout(new BorderLayout());

        getContentPane().add(ustBant(rol), BorderLayout.NORTH);
        getContentPane().add(ortaAlan(), BorderLayout.CENTER);
        getContentPane().add(altAlan(), BorderLayout.SOUTH);

        tabloyuYenile();
        // Öğrenci girişinde okunmamış tebrik mesajı varsa göster
        if (!yonetici) SwingUtilities.invokeLater(this::mesajlariGoster);
    }

    // ---------- ARAYÜZ PARÇALARI ----------

    private JPanel ustBant(String rol) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(GirisEkrani.LACIVERT);
        p.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel baslik = new JLabel("METADS  |  Çalışma Planları");
        baslik.setFont(GirisEkrani.BASLIK);
        baslik.setForeground(Color.WHITE);
        p.add(baslik, BorderLayout.WEST);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        sag.setOpaque(false);
        JLabel hosgeldin = new JLabel("Hoş geldin, " + kullaniciAdi + " (" + rol + ")");
        hosgeldin.setFont(GirisEkrani.NORMAL);
        hosgeldin.setForeground(new Color(190, 200, 230));
        sag.add(hosgeldin);

        JButton btnCikis = new JButton("ÇIKIŞ YAP");
        GirisEkrani.butonStili(btnCikis, Color.WHITE, GirisEkrani.LACIVERT);
        btnCikis.setPreferredSize(new Dimension(120, 34));
        btnCikis.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Çıkış yapmak istediğinize emin misiniz?",
                    "Çıkış", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                dispose();
                GirisEkrani.main(new String[0]);
            }
        });
        sag.add(btnCikis);
        p.add(sag, BorderLayout.EAST);
        return p;
    }

    private JPanel ortaAlan() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(15, 25, 5, 25));

        // Arama ve sıralama satırı
        JPanel arama = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        arama.setOpaque(false);

        JLabel lblAra = new JLabel("Ara (ders / konu):");
        lblAra.setFont(GirisEkrani.KALIN);
        arama.add(lblAra);

        txtAra = new JTextField();
        txtAra.setPreferredSize(new Dimension(260, 32));
        GirisEkrani.alanStili(txtAra);
        txtAra.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { tabloyuYenile(); }
            public void removeUpdate(DocumentEvent e) { tabloyuYenile(); }
            public void changedUpdate(DocumentEvent e) { tabloyuYenile(); }
        });
        arama.add(txtAra);

        JLabel lblSirala = new JLabel("Sırala:");
        lblSirala.setFont(GirisEkrani.KALIN);
        arama.add(lblSirala);

        cmbSirala = new JComboBox<>(new String[] { "Varsayılan", "Tarihe göre", "Hedef süreye göre" });
        cmbSirala.setFont(GirisEkrani.NORMAL);
        cmbSirala.setBackground(Color.WHITE);
        cmbSirala.addActionListener(e -> tabloyuYenile());
        arama.add(cmbSirala);

        p.add(arama, BorderLayout.NORTH);

        // Tablo
        String[] kolonlar = { "ID", "Kullanıcı", "Ders", "Konu", "Hedef (dk)", "Tarih", "Açıklama" };
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int kolon) { return false; }
        };
        tablo = new JTable(tabloModeli);
        tablo.setRowHeight(28);
        tablo.setFont(GirisEkrani.NORMAL);
        tablo.getTableHeader().setFont(GirisEkrani.KALIN);
        tablo.setSelectionBackground(GirisEkrani.MAVI);
        tablo.setSelectionForeground(Color.WHITE);
        tablo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) secileniFormaAl();
        });
        p.add(new JScrollPane(tablo), BorderLayout.CENTER);
        return p;
    }

    private JPanel altAlan() {
        // Yönetici plan eklemez/silmez: sadece yönetici paneli ve takvim butonları olur
        if (yonetici) {
            JPanel y = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            y.setOpaque(false);
            y.setBorder(BorderFactory.createEmptyBorder(5, 25, 20, 25));
            JButton btnYon = buton("YÖNETİCİ PANELİ", new Color(120, 80, 200));
            btnYon.setPreferredSize(new Dimension(180, 38));
            btnYon.addActionListener(e -> {
                new YoneticiPaneli(this, kullaniciAdi, planServisi.getAnaPlanListesi()).setVisible(true);
                tabloyuYenile();
            });
            JButton btnTak = buton("TAKVİM", GirisEkrani.LACIVERT);
            btnTak.addActionListener(e -> takvimiAc());
            y.add(btnYon);
            y.add(btnTak);
            return y;
        }

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(5, 25, 20, 25));

        // Form: üst satır etiketler, alt satır giriş alanları
        JPanel form = new JPanel(new GridLayout(2, 5, 10, 4));
        form.setOpaque(false);
        String[] etiketler = { "Ders", "Konu", "Hedef süre (dk)", "Tarih (yyyy-aa-gg)", "Açıklama" };
        for (String metin : etiketler) {
            JLabel l = new JLabel(metin);
            l.setFont(GirisEkrani.KALIN);
            l.setForeground(GirisEkrani.GRI_YAZI);
            form.add(l);
        }
        txtDers = new JTextField();
        txtKonu = new JTextField();
        txtSure = new JTextField();
        txtTarih = new JTextField(LocalDate.now().toString());
        txtAciklama = new JTextField();
        JTextField[] alanlar = { txtDers, txtKonu, txtSure, txtTarih, txtAciklama };
        for (JTextField f : alanlar) {
            GirisEkrani.alanStili(f);
            form.add(f);
        }
        p.add(form, BorderLayout.NORTH);

        // Butonlar
        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        butonlar.setOpaque(false);

        JButton btnEkle = buton("EKLE", GirisEkrani.MAVI);
        btnEkle.addActionListener(e -> planEkle());
        JButton btnGuncelle = buton("GÜNCELLE", new Color(230, 150, 30));
        btnGuncelle.addActionListener(e -> planGuncelle());
        JButton btnSil = buton("SİL", new Color(200, 60, 60));
        btnSil.addActionListener(e -> planSil());
        JButton btnSiradaki = buton("SIRADAKİ GÖREV", new Color(40, 160, 100));
        btnSiradaki.setPreferredSize(new Dimension(170, 38));
        btnSiradaki.addActionListener(e -> siradakiGorev());
        JButton btnTakvim = buton("TAKVİM", GirisEkrani.LACIVERT);
        btnTakvim.addActionListener(e -> takvimiAc());

        butonlar.add(btnEkle);
        butonlar.add(btnGuncelle);
        butonlar.add(btnSil);
        butonlar.add(btnSiradaki);
        butonlar.add(btnTakvim);

        if (!yonetici) {
            JButton btnPanel = buton("ÖĞRENCİ PANELİ", new Color(120, 80, 200));
            btnPanel.setPreferredSize(new Dimension(170, 38));
            btnPanel.addActionListener(e -> {
                new OgrenciPaneli(this, kullaniciAdi, kullaniciId, planServisi.getAnaPlanListesi()).setVisible(true);
                tabloyuYenile();
            });
            butonlar.add(btnPanel);

            JButton btnMesaj = buton("MESAJLARIM", new Color(40, 160, 100));
            btnMesaj.addActionListener(e -> {
                List<String> hepsi = MesajDeposu.tumunuAl(kullaniciAdi);
                if (hepsi.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Henüz mesajın yok.");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                for (String m : hepsi) sb.append(m).append("\n\n");
                JOptionPane.showMessageDialog(this, sb.toString().trim(), "Mesajlarım",
                        JOptionPane.INFORMATION_MESSAGE);
            });
            butonlar.add(btnMesaj);
        }

        p.add(butonlar, BorderLayout.SOUTH);
        return p;
    }

    private JButton buton(String yazi, Color renk) {
        JButton b = new JButton(yazi);
        GirisEkrani.butonStili(b, renk, Color.WHITE);
        b.setPreferredSize(new Dimension(130, 38));
        return b;
    }

    // ---------- İŞLEMLER ----------

    /** Yönetici hepsini, öğrenci sadece kendi planlarını görür. Arama ve sıralama uygulanır. */
    private List<CalismaPlani> gorunenPlanlar() {
        List<CalismaPlani> gorunecek = new ArrayList<>();
        for (CalismaPlani p : planlar.listele()) {
            if (yonetici || p.getKullaniciId() == kullaniciId) gorunecek.add(p);
        }
        List<CalismaPlani> sonuc = AramaSiralamaMotoru.ara(gorunecek, txtAra.getText());

        String secim = (String) cmbSirala.getSelectedItem();
        if ("Tarihe göre".equals(secim)) {
            AramaSiralamaMotoru.tariheGoreSirala(sonuc);
        } else if ("Hedef süreye göre".equals(secim)) {
            AramaSiralamaMotoru.sureyeGoreSirala(sonuc);
        }
        return sonuc;
    }

    private void tabloyuYenile() {
        tabloModeli.setRowCount(0);
        // Plan sahibinin adı Merve'nin karma tablosundan (HashTable) bulunur
        KimlikIsimTablosu adlar = UygulamaServisleri.getir().kullaniciIsimTablosu();
        for (CalismaPlani p : gorunenPlanlar()) {
            String sahip = adlar.isimBul(p.getKullaniciId());
            tabloModeli.addRow(new Object[] {
                p.getPlanId(), sahip == null ? "?" : sahip, p.getDersAdi(), p.getKonu(),
                p.getHedefSureDakika(), p.getPlanTarihi(), p.getAciklama()
            });
        }
    }

    private void planEkle() {
        try {
            String ders = txtDers.getText().trim();
            String konu = txtKonu.getText().trim();
            String aciklama = txtAciklama.getText().trim();
            int sure = GirisDogrulama.sureOku(txtSure.getText());
            LocalDate tarih = LocalDate.parse(txtTarih.getText().trim());
            alanlariKontrolEt(ders, konu, sure, aciklama, tarih, -1);

            CalismaPlani plan = new CalismaPlani(yeniPlanId(), kullaniciId, ders, konu, sure, tarih, aciklama);
            if (!planServisi.planEkle(plan)) {
                uyar("Bu plan kimliği zaten kullanılıyor.");
                return;
            }
            planlar.dosyayaKaydet();
            new GorevDurumDeposu().ayarla(plan.getPlanId(), "BEKLIYOR"); // eski kimlikten kalan durumu temizle
            formuTemizle();
            tabloyuYenile();
        } catch (DateTimeParseException ex) {
            uyar("Tarih yyyy-aa-gg biçiminde olmalıdır (örn. 2026-12-20).");
        } catch (IllegalArgumentException ex) {
            uyar(ex.getMessage());
        }
    }

    private void planGuncelle() {
        Integer id = seciliPlanId();
        if (id == null) {
            uyar("Önce tablodan bir plan seçin.");
            return;
        }
        try {
            String ders = txtDers.getText().trim();
            String konu = txtKonu.getText().trim();
            String aciklama = txtAciklama.getText().trim();
            int sure = GirisDogrulama.sureOku(txtSure.getText());
            LocalDate tarih = LocalDate.parse(txtTarih.getText().trim());
            CalismaPlani mevcut = planlar.planAra(id);
            if (mevcut != null && mevcut.getPlanTarihi().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Geçmiş tarihli bir plan değiştirilemez.");
            }
            alanlariKontrolEt(ders, konu, sure, aciklama, tarih, id);

            CalismaPlani seciliPlan = planlar.planAra(id);
            if (seciliPlan != null && servisler.kayitServisi().planGuncelleVeKaydiUyarla(
                    seciliPlan.getKullaniciId(), id, ders, konu, sure, tarih, aciklama, planServisi)) {
                tabloyuYenile();
                JOptionPane.showMessageDialog(this, "Plan güncellendi.");
            }
        } catch (DateTimeParseException ex) {
            uyar("Tarih yyyy-aa-gg biçiminde olmalıdır (örn. 2026-12-20).");
        } catch (IllegalArgumentException ex) {
            uyar(ex.getMessage());
        }
    }

    private void planSil() {
        Integer id = seciliPlanId();
        if (id == null) {
            uyar("Önce tablodan bir plan seçin.");
            return;
        }
        CalismaPlani silinecek = planlar.planAra(id);
        if (silinecek != null && silinecek.getPlanTarihi().isBefore(LocalDate.now())) {
            uyar("Geçmiş tarihli bir plan silinemez.");
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this, "Seçili plan silinsin mi?", "Silme onayı",
                JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION && servisler.kayitServisi().planSilVeKayitlariKaldir(kullaniciId, id, planServisi)) {
            formuTemizle();
            tabloyuYenile();
        }
    }

    /** Görünen planlardan çalışma sırası önerir ve sıradaki görevi gösterir. */
    private void siradakiGorev() {
        GorevDurumDeposu durumlar = new GorevDurumDeposu();
        CalismaSirasiServisi sira = new CalismaSirasiServisi(kullaniciId, planlar,
                id -> "BEKLIYOR".equals(durumlar.al(id)) && servisler.hesaplama().kalanSureDakika(id) > 0);
        CalismaPlani p = sira.siradakiOneri(gorunenPlanlar());
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Bu listede çalışılacak görev kalmadı.");
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Sıradaki görev:\n\n" + p.getDersAdi() + " - " + p.getKonu()
                + "\nHedef: " + p.getHedefSureDakika() + " dk"
                + "\nTarih: " + p.getPlanTarihi(),
                "Sıradaki Görev", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Kullanıcının görebildiği planlarla takvimi açar (yönetici hepsini, öğrenci kendisininkini). */
    private void takvimiAc() {
        List<CalismaPlani> gorunen = new ArrayList<>();
        GorevDurumDeposu durumlar = new GorevDurumDeposu();
        for (CalismaPlani p : planlar.listele()) {
            // Yarına aktarılan görevin eski kaydı takvimde tekrar görünmez (sade görünüm)
            if (durumlar.al(p.getPlanId()).equals("ERTELENDI")) continue;
            if (yonetici || p.getKullaniciId() == kullaniciId) gorunen.add(p);
        }
        new TakvimEkrani(gorunen, yonetici ? UygulamaServisleri.getir().kullaniciIsimTablosu() : null).setVisible(true);
    }

    // ---------- YARDIMCI METOTLAR ----------

    /** Metin, süre ve tarih kontrolleri: görünmez karakter, uzunluk, geçmiş tarih ve 24 saat sınırı. */
    private void alanlariKontrolEt(String ders, String konu, int sure, String aciklama,
                                   LocalDate tarih, int haricPlanId) {
        GirisDogrulama.metin("Ders adı", ders, GirisDogrulama.MAX_DERS, true);
        GirisDogrulama.metin("Konu", konu, GirisDogrulama.MAX_KONU, true);
        GirisDogrulama.metin("Açıklama", aciklama, GirisDogrulama.MAX_ACIKLAMA, false);
        GirisDogrulama.tarih(tarih);
        int mevcut = GirisDogrulama.gunlukToplam(planlar.listele(), kullaniciId, tarih, haricPlanId,
                new GorevDurumDeposu());
        GirisDogrulama.sure(sure, mevcut);
    }

    private int yeniPlanId() {
        int en = 0;
        for (CalismaPlani p : planlar.listele()) {
            if (p.getPlanId() > en) en = p.getPlanId();
        }
        return en + 1;
    }

    private Integer seciliPlanId() {
        int satir = tablo.getSelectedRow();
        if (satir < 0) return null;
        return (Integer) tabloModeli.getValueAt(satir, 0);
    }

    private void secileniFormaAl() {
        if (txtDers == null) return; // yönetici ekranında form yok
        int satir = tablo.getSelectedRow();
        if (satir < 0) return;
        txtDers.setText(String.valueOf(tabloModeli.getValueAt(satir, 2)));
        txtKonu.setText(String.valueOf(tabloModeli.getValueAt(satir, 3)));
        txtSure.setText(String.valueOf(tabloModeli.getValueAt(satir, 4)));
        txtTarih.setText(String.valueOf(tabloModeli.getValueAt(satir, 5)));
        Object aciklama = tabloModeli.getValueAt(satir, 6);
        txtAciklama.setText(aciklama == null ? "" : aciklama.toString());
    }

    private void formuTemizle() {
        txtDers.setText("");
        txtKonu.setText("");
        txtSure.setText("");
        txtTarih.setText(LocalDate.now().toString());
        txtAciklama.setText("");
        tablo.clearSelection();
    }
    
    /** Öğrenci girişinde okunmamış tebrik mesajlarını gösterir. */
    private void mesajlariGoster() {
        List<String> mesajlar = MesajDeposu.okunmamisleriAl(kullaniciAdi);
        if (mesajlar.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (String m : mesajlar) sb.append(m).append("\n\n");
        JOptionPane.showMessageDialog(this, sb.toString().trim(), "Yeni Mesajların",
                JOptionPane.INFORMATION_MESSAGE);
    }
    

    private void uyar(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }

    /** Kullanıcı kimliğini Diyar'ın kullanıcı listesinden alır. */
    private static int kullaniciIdBul(String ad) {
        Kullanici k = UygulamaServisleri.getir().kullaniciBul(ad);
        return k == null ? 1 : k.getKullaniciId();
    }
}

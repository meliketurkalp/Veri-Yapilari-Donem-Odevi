package tr.edu.inonubm.studyapp.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.model.Kullanici;
import tr.edu.inonubm.studyapp.service.UygulamaServisleri;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;

/** Öğrenci paneli: solda takvim, ortada defter gibi görev listesi (✔ / ✘), altta ilerleme ve görev ekleme. */
@SuppressWarnings("serial")
public class OgrenciPaneli extends JDialog {

    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final String[] GUNLER = { "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz" };
    private static final Color YESIL = new Color(40, 160, 100);
    private static final Color KIRMIZI = new Color(200, 60, 60);
    private static final Color TURUNCU = new Color(230, 150, 30);
    private static final Color PLANLI = new Color(225, 235, 255);

    private final String kullaniciAdi;
    private final int kullaniciId;
    private final CiftYonluBagliListe<CalismaPlani> planlar;
    private final GorevDurumDeposu durumlar = new GorevDurumDeposu();
    private final UygulamaServisleri servisler = UygulamaServisleri.getir();

    private LocalDate secili = LocalDate.now();
    private YearMonth ay = YearMonth.now();
    private final List<String> satirDurum = new ArrayList<>();

    private JLabel lblBilgi, lblAy, lblTarih, lblOzet;
    private JButton btnOnayla, btnAktarimGeriAl;
    private JPanel izgara;
    private JProgressBar cubuk;
    private DefaultTableModel model;
    private JTable tablo;
    private JTextField txtDers, txtKonu, txtSure, txtAciklama;
    private JButton btnEkle, btnErtele, btnSil;

    public OgrenciPaneli(JFrame ebeveyn, String kullaniciAdi, int kullaniciId,
                         CiftYonluBagliListe<CalismaPlani> planlar) {
        super(ebeveyn, "METADS - Öğrenci Paneli", true);
        this.kullaniciAdi = kullaniciAdi;
        this.kullaniciId = kullaniciId;
        this.planlar = planlar;

        setSize(1150, 790);
        setLocationRelativeTo(ebeveyn);
        getContentPane().setBackground(GirisEkrani.ARKAPLAN);
        getContentPane().setLayout(new BorderLayout());

        getContentPane().add(ustAlan(), BorderLayout.NORTH);
        getContentPane().add(takvimAlani(), BorderLayout.WEST);
        getContentPane().add(gorevAlani(), BorderLayout.CENTER);

        profilYukle();
        yenile();
        javax.swing.SwingUtilities.invokeLater(this::gecikmisPlanlariHatirlat);
    }

    // ---------- ARAYÜZ ----------

    private JPanel ustAlan() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(GirisEkrani.LACIVERT);
        p.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel baslik = new JLabel("Öğrenci Paneli  |  " + kullaniciAdi);
        baslik.setFont(GirisEkrani.BASLIK.deriveFont(20f));
        baslik.setForeground(Color.WHITE);
        JButton btnDon = new JButton("ANA SAYFAYA DÖN");
        GirisEkrani.butonStili(btnDon, Color.WHITE, GirisEkrani.LACIVERT);
        btnDon.setPreferredSize(new Dimension(170, 34));
        btnDon.addActionListener(e -> dispose());
        JPanel ustSatir = new JPanel(new BorderLayout());
        ustSatir.setOpaque(false);
        ustSatir.add(baslik, BorderLayout.WEST);
        ustSatir.add(btnDon, BorderLayout.EAST);
        p.add(ustSatir, BorderLayout.NORTH);

        lblBilgi = new JLabel(" ");
        lblBilgi.setFont(GirisEkrani.NORMAL);
        lblBilgi.setForeground(new Color(190, 200, 230));
        p.add(lblBilgi, BorderLayout.CENTER);
        return p;
    }

    /** Sol taraf: küçük aylık takvim. */
    private JPanel takvimAlani() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 5));
        p.setPreferredSize(new Dimension(330, 0));

        JPanel ust = new JPanel(new BorderLayout());
        ust.setOpaque(false);
        JButton onceki = kucukButon("<");
        onceki.addActionListener(e -> { ay = ay.minusMonths(1); takvimCiz(); });
        JButton sonraki = kucukButon(">");
        sonraki.addActionListener(e -> { ay = ay.plusMonths(1); takvimCiz(); });
        lblAy = new JLabel("", SwingConstants.CENTER);
        lblAy.setFont(GirisEkrani.KALIN.deriveFont(16f));
        lblAy.setForeground(GirisEkrani.LACIVERT);
        ust.add(onceki, BorderLayout.WEST);
        ust.add(lblAy, BorderLayout.CENTER);
        ust.add(sonraki, BorderLayout.EAST);
        p.add(ust, BorderLayout.NORTH);

        izgara = new JPanel(new GridLayout(7, 7, 3, 3));
        izgara.setOpaque(false);
        izgara.setPreferredSize(new Dimension(290, 340));
        JPanel kap = new JPanel(new BorderLayout());
        kap.setOpaque(false);
        kap.add(izgara, BorderLayout.NORTH);
        p.add(kap, BorderLayout.CENTER);

        JButton bugun = buton("BUGÜN", GirisEkrani.MAVI);
        bugun.addActionListener(e -> {
            secili = LocalDate.now();
            ay = YearMonth.from(secili);
            yenile();
        });
        p.add(bugun, BorderLayout.SOUTH);
        return p;
    }

    /** Orta kısım: seçili günün görevleri, ilerleme çubuğu ve görev ekleme formu. */
    private JPanel gorevAlani() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 20));

        lblTarih = new JLabel("");
        lblTarih.setFont(GirisEkrani.BASLIK.deriveFont(20f));
        lblTarih.setForeground(GirisEkrani.LACIVERT);
        p.add(lblTarih, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[] { "Durum", "ID", "Ders", "Konu", "Hedef (dk)", "Açıklama" }, 0) {
            @Override
            public boolean isCellEditable(int satir, int kolon) { return false; }
        };
        tablo = new JTable(model);
        tablo.setRowHeight(36);
        tablo.setFont(GirisEkrani.NORMAL);
        tablo.getTableHeader().setFont(GirisEkrani.KALIN);
        tablo.setSelectionBackground(new Color(210, 225, 255));
        tablo.setSelectionForeground(Color.BLACK);
        tablo.setDefaultRenderer(Object.class, new SatirRenderer());
        tablo.getColumnModel().getColumn(0).setMaxWidth(70);
        tablo.getColumnModel().getColumn(0).setMinWidth(70);
        tablo.getColumnModel().getColumn(1).setMaxWidth(50);
        tablo.getColumnModel().getColumn(4).setMaxWidth(100);
        tablo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int satir = tablo.rowAtPoint(e.getPoint());
                int kolon = tablo.columnAtPoint(e.getPoint());
                if (satir >= 0 && kolon == 0) {
                    tablo.setRowSelectionInterval(satir, satir);
                    isaretiDegistir();
                }
            }
        });
        p.add(new JScrollPane(tablo), BorderLayout.CENTER);

        // Alt kısım
        JPanel alt = new JPanel(new BorderLayout(0, 8));
        alt.setOpaque(false);

        JPanel ilerleme = new JPanel(new BorderLayout(0, 4));
        ilerleme.setOpaque(false);
        lblOzet = new JLabel(" ");
        lblOzet.setFont(GirisEkrani.KALIN);
        lblOzet.setForeground(GirisEkrani.GRI_YAZI);
        cubuk = new JProgressBar(0, 100);
        cubuk.setStringPainted(true);
        cubuk.setForeground(YESIL);
        cubuk.setPreferredSize(new Dimension(100, 24));
        ilerleme.add(lblOzet, BorderLayout.NORTH);
        ilerleme.add(cubuk, BorderLayout.CENTER);
        alt.add(ilerleme, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 3));
        form.setOpaque(false);
        for (String e : new String[] { "Ders", "Konu", "Hedef süre (dk)", "Açıklama" }) {
            JLabel l = new JLabel(e);
            l.setFont(GirisEkrani.KALIN);
            l.setForeground(GirisEkrani.GRI_YAZI);
            form.add(l);
        }
        txtDers = new JTextField();
        txtKonu = new JTextField();
        txtSure = new JTextField();
        txtAciklama = new JTextField();
        for (JTextField f : new JTextField[] { txtDers, txtKonu, txtSure, txtAciklama }) {
            GirisEkrani.alanStili(f);
            form.add(f);
        }
        alt.add(form, BorderLayout.CENTER);

        JPanel butonlar = new JPanel(new java.awt.GridLayout(2, 3, 10, 8));
        butonlar.setOpaque(false);
        btnEkle = buton("GÖREV EKLE", GirisEkrani.MAVI);
        btnEkle.addActionListener(e -> gorevEkle());
        btnErtele = buton("YARINA ERTELE", TURUNCU);
        btnErtele.addActionListener(e -> yarinaAktar());
        btnSil = buton("SİL", KIRMIZI);
        btnSil.addActionListener(e -> gorevSil());
        butonlar.add(btnEkle);
        butonlar.add(btnErtele);
        butonlar.add(btnSil);
        JButton btnGeriAl = buton("SİLMEYİ GERİ AL", GirisEkrani.LACIVERT);
        btnGeriAl.addActionListener(e -> silmeyiGeriAl());
        butonlar.add(btnGeriAl);
        btnAktarimGeriAl = buton("ERTELEMEYİ GERİ AL", new Color(120, 80, 200));
        btnAktarimGeriAl.addActionListener(e -> aktarimiGeriAl());
        butonlar.add(btnAktarimGeriAl);
        btnOnayla = buton("GÜNÜ ONAYLA", new Color(40, 160, 100));
        btnOnayla.addActionListener(e -> gunuOnayla());
        butonlar.add(btnOnayla);
        alt.add(butonlar, BorderLayout.SOUTH);

        p.add(alt, BorderLayout.SOUTH);
        return p;
    }

    private JButton buton(String yazi, Color renk) {
        JButton b = new JButton(yazi);
        GirisEkrani.butonStili(b, renk, Color.WHITE);
        b.setPreferredSize(new Dimension(150, 36));
        return b;
    }

    private JButton kucukButon(String yazi) {
        JButton b = new JButton(yazi);
        GirisEkrani.butonStili(b, GirisEkrani.LACIVERT, Color.WHITE);
        b.setPreferredSize(new Dimension(46, 30));
        return b;
    }

    // ---------- TABLO GÖRÜNÜMÜ (defter işaretleri) ----------

    /** Durum sütununda ✔ / ✘ / ○ / ➜ gösterir, tamamlanan satırların yazısını çizer. */
    private class SatirRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object deger, boolean secildi,
                                                       boolean odak, int satir, int kolon) {
            String d = satir < satirDurum.size() ? satirDurum.get(satir) : "BEKLIYOR";
            boolean ustuCizili = d.equals("TAMAMLANDI") || d.equals("ERTELENDI");
            String metin = deger == null ? "" : deger.toString();
            if (kolon != 0 && ustuCizili) {
                metin = "<html><strike>" + metin.replace("&", "&amp;").replace("<", "&lt;") + "</strike></html>";
            }
            super.getTableCellRendererComponent(t, metin, secildi, odak, satir, kolon);

            if (kolon == 0) {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("Segoe UI Symbol", Font.BOLD, 22));
                String isaret;
                Color renk;
                if (d.equals("TAMAMLANDI")) { isaret = "✔"; renk = YESIL; }
                else if (d.equals("ERTELENDI")) { isaret = "➜"; renk = TURUNCU; }
                else if (gecmisMi()) { isaret = "✘"; renk = KIRMIZI; }
                else { isaret = "○"; renk = Color.GRAY; }
                setText(isaret);
                setForeground(renk);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
                setFont(GirisEkrani.NORMAL);
                setForeground(ustuCizili ? Color.GRAY : Color.BLACK);
            }
            return this;
        }
    }

    // ---------- TAKVİM ÇİZİMİ ----------

    private void takvimCiz() {
        lblAy.setText(ay.getMonth().getDisplayName(TextStyle.FULL, TR) + " " + ay.getYear());
        izgara.removeAll();
        for (String g : GUNLER) {
            JLabel l = new JLabel(g, SwingConstants.CENTER);
            l.setFont(GirisEkrani.KALIN);
            l.setForeground(GirisEkrani.GRI_YAZI);
            izgara.add(l);
        }
        int bos = ay.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i = 0; i < bos; i++) izgara.add(new JLabel());

        LocalDate bugun = LocalDate.now();
        for (int gun = 1; gun <= ay.lengthOfMonth(); gun++) {
            LocalDate tarih = ay.atDay(gun);
            String durum = gunDurumu(tarih);

            String isaret = "&nbsp;";
            Color arka = Color.WHITE;
            Color yazi = GirisEkrani.GRI_YAZI;
            switch (durum) {
                case "TAMAM":     isaret = "✔"; arka = new Color(205, 240, 220); yazi = YESIL; break;
                case "EKSIK":     isaret = "✘"; arka = new Color(250, 215, 215); yazi = KIRMIZI; break;
                case "BEKLIYOR":  isaret = "○"; arka = PLANLI; yazi = GirisEkrani.LACIVERT; break;
                case "ERTELENDI": isaret = "➜"; arka = new Color(255, 235, 205); yazi = TURUNCU; break;
                default: break;
            }
            if (tarih.equals(secili)) {
                arka = GirisEkrani.MAVI;
                yazi = Color.WHITE;
            }

            JButton b = new JButton("<html><center>" + gun
                    + "<br><span style='font-size:9px'>" + isaret + "</span></center></html>");
            b.setMargin(new Insets(0, 0, 0, 0));
            GirisEkrani.butonStili(b, arka, yazi);
            if (tarih.equals(bugun)) {
                b.setBorderPainted(true);
                b.setBorder(BorderFactory.createLineBorder(GirisEkrani.LACIVERT, 2));
            }
            b.addActionListener(e -> { secili = tarih; yenile(); });
            izgara.add(b);
        }
        for (int i = bos + ay.lengthOfMonth(); i < 42; i++) izgara.add(new JLabel());
        izgara.revalidate();
        izgara.repaint();
    }

    /** Günün durumu: BOS, TAMAM, EKSIK (geçmişte yapılmamış), BEKLIYOR, ERTELENDI. */
    private String gunDurumu(LocalDate tarih) {
        int toplam = 0, biten = 0, ertelenen = 0;
        for (CalismaPlani p : planlar.listele()) {
            if (p.getKullaniciId() != kullaniciId || !p.getPlanTarihi().equals(tarih)) continue;
            String d = durumlar.al(p.getPlanId());
            if (d.equals("ERTELENDI")) {
                ertelenen++;
            } else {
                toplam++;
                if (d.equals("TAMAMLANDI")) biten++;
            }
        }
        if (toplam == 0 && ertelenen == 0) return "BOS";
        if (toplam == 0) return "ERTELENDI";
        if (biten == toplam && ertelenen == 0) return "TAMAM";
        return tarih.isBefore(LocalDate.now()) ? "EKSIK" : "BEKLIYOR";
    }

    // ---------- GÖREV İŞLEMLERİ ----------

    private boolean gecmisMi() {
        return secili.isBefore(LocalDate.now());
    }

    private List<CalismaPlani> gununPlanlari() {
        List<CalismaPlani> sonuc = new ArrayList<>();
        for (CalismaPlani p : planlar.listele()) {
            if (p.getKullaniciId() == kullaniciId && p.getPlanTarihi().equals(secili)) sonuc.add(p);
        }
        return sonuc;
    }

    private void yenile() {
        durumlar.onar(id -> planlar.planAra(id) != null);
        lblTarih.setText(secili + (gecmisMi() ? "  (geçmiş - değiştirilemez)" : ""));
        model.setRowCount(0);
        satirDurum.clear();
        int toplam = 0, biten = 0;
        for (CalismaPlani p : gununPlanlari()) {
            String d = durumlar.al(p.getPlanId());
            satirDurum.add(d);
            Integer kaynak = durumlar.kaynakId(p.getPlanId());
            String ders = kaynak == null ? p.getDersAdi() : p.getDersAdi() + " (tekrar, #" + kaynak + "'den)";
            model.addRow(new Object[] { "", p.getPlanId(), ders, p.getKonu(),
                    p.getHedefSureDakika(), p.getAciklama() });
            toplam += p.getHedefSureDakika(); // ertelenen görev de toplama dahil: yüzdeyi düşürür
        }
        // Tamamlanan süreyi Diyar'ın HesaplamaMotoru çalışma kayıtlarından hesaplar
        biten = Math.min(toplam, servisler.hesaplama().gunlukToplamDakika(kullaniciId, secili));
        cubuk.setValue(toplam == 0 ? 0 : (int) (biten * 100L / toplam));
        boolean onayli = servisler.gunlukTakip().onayliMi(kullaniciId, secili);
        lblOzet.setText("Günlük ilerleme: " + biten + " / " + toplam + " dk"
                + (toplam == 0 ? "" : onayli ? "     |     Gün onaylandı ✔" : "     |     Gün henüz onaylanmadı"));

        boolean kilit = gecmisMi();
        btnEkle.setEnabled(!kilit);
        btnErtele.setEnabled(!kilit);
        btnSil.setEnabled(!kilit);
        btnAktarimGeriAl.setEnabled(!kilit);
        btnOnayla.setEnabled(secili.equals(LocalDate.now()) && toplam > 0 && !onayli);
        takvimCiz();
    }

    /** Durum sütununa tıklanınca ○ ile ✔ arasında geçiş yapar. */
    private void isaretiDegistir() {
        Integer id = seciliPlanId();
        if (id == null) return;
        if (!secili.equals(LocalDate.now())) {
            uyar("Görevler sadece o günün içinde işaretlenebilir.");
            return;
        }
        String d = durumlar.al(id);
        if (d.equals("ERTELENDI")) { uyar("Ertelenen görev işaretlenemez."); return; }
        CalismaPlani plan = planlar.planAra(id);
        if (plan == null) return;
        try {
            if (d.equals("TAMAMLANDI")) {
                servisler.gorevTamamlanmadi(kullaniciId, id);
                durumlar.ayarla(id, "BEKLIYOR");
            } else {
                servisler.gorevTamamlandi(kullaniciId, id, secili, plan.getHedefSureDakika());
                durumlar.ayarla(id, "TAMAMLANDI");
            }
        } catch (IllegalArgumentException ex) {
            uyar(ex.getMessage());
        }
        yenile();
    }

    private void gorevEkle() {
        if (gecmisMi()) { uyar("Geçmiş güne görev eklenemez."); return; }
        try {
            String ders = txtDers.getText().trim();
            String konu = txtKonu.getText().trim();
            String aciklama = txtAciklama.getText().trim();
            int sure = GirisDogrulama.sureOku(txtSure.getText());
            GirisDogrulama.metin("Ders adı", ders, GirisDogrulama.MAX_DERS, true);
            GirisDogrulama.metin("Konu", konu, GirisDogrulama.MAX_KONU, true);
            GirisDogrulama.metin("Açıklama", aciklama, GirisDogrulama.MAX_ACIKLAMA, false);
            GirisDogrulama.tarih(secili);
            GirisDogrulama.sure(sure, GirisDogrulama.gunlukToplam(planlar.listele(), kullaniciId, secili, -1, durumlar));
            CalismaPlani plan = new CalismaPlani(yeniPlanId(), kullaniciId, ders, konu, sure, secili, aciklama);
            planlar.ekle(plan);
            planlar.dosyayaKaydet();
            durumlar.yeniPlan(plan.getPlanId()); // eski kimlikten kalan durumu temizle
            txtDers.setText("");
            txtKonu.setText("");
            txtSure.setText("");
            txtAciklama.setText("");
            yenile();
        } catch (IllegalArgumentException ex) {
            uyar(ex.getMessage());
        }
    }

    private void yarinaAktar() {
        Integer id = seciliPlanId();
        if (id == null) { uyar("Önce tablodan bir görev seçin."); return; }
        String d = durumlar.al(id);
        if (d.equals("TAMAMLANDI")) { uyar("Tamamlanan görev ertelenemez."); return; }
        if (d.equals("ERTELENDI")) { uyar("Bu görev zaten ertelenmiş."); return; }

        CalismaPlani eski = planlar.planAra(id);
        if (eski == null) return;
        try {
            GirisDogrulama.sure(eski.getHedefSureDakika(), GirisDogrulama.gunlukToplam(
                    planlar.listele(), kullaniciId, secili.plusDays(1), -1, durumlar));
        } catch (IllegalArgumentException ex) {
            uyar("Ertelenemedi. " + ex.getMessage());
            return;
        }
        CalismaPlani yeni = new CalismaPlani(yeniPlanId(), kullaniciId, eski.getDersAdi(), eski.getKonu(),
                eski.getHedefSureDakika(), secili.plusDays(1), eski.getAciklama());
        planlar.ekle(yeni);
        planlar.dosyayaKaydet();
        durumlar.yeniPlan(yeni.getPlanId()); // bu kimliğe ait eski bağ kalmasın
        durumlar.ertele(id, yeni.getPlanId()); // geri alabilmek için yarına açılan planın kimliği saklanır
        yenile();
    }

    /** Yarına aktarılan görevi geri alır: yarına açılan kopya silinir, görev yeniden bekliyor olur. */
    private void aktarimiGeriAl() {
        Integer id = seciliPlanId();
        if (id == null) { uyar("Önce tablodan ertelenmiş (➜) bir görev seçin."); return; }
        if (!durumlar.al(id).equals("ERTELENDI")) { uyar("Seçili görev ertelenmemiş."); return; }
        CalismaPlani eski = planlar.planAra(id);
        if (eski == null) return;

        Integer kopyaId = durumlar.kopyaId(id);
        if (kopyaId == null) kopyaId = kopyaBul(eski);   // eski kayıtlarda bağ yoksa aynı bilgili planı ara
        if (kopyaId != null && planlar.planAra(kopyaId) != null) {
            String kd = durumlar.al(kopyaId);
            if (kd.equals("TAMAMLANDI")) { uyar("Ertelenen görevin tekrarı tamamlanmış, geri alınamaz."); return; }
            if (kd.equals("ERTELENDI")) { uyar("Bu görev tekrar ertelenmiş. Önce sonraki günden geri al."); return; }
            if (!servisler.planServisi().planSil(kopyaId)) { uyar("Ertelenen görevin tekrarı silinemedi."); return; }
            durumlar.ayarla(kopyaId, "BEKLIYOR");
        }
        durumlar.ayarla(id, "BEKLIYOR");
        yenile();
    }

    /** Eski aktarımlarda kopya bağı yoksa: aynı kullanıcı, ders, konu, süre ve ertesi gün tarihli planı bulur. */
    private Integer kopyaBul(CalismaPlani eski) {
        for (CalismaPlani p : planlar.listele()) {
            if (p.getPlanId() != eski.getPlanId() && p.getKullaniciId() == kullaniciId
                    && p.getPlanTarihi().equals(eski.getPlanTarihi().plusDays(1))
                    && p.getDersAdi().equals(eski.getDersAdi()) && p.getKonu().equals(eski.getKonu())
                    && p.getHedefSureDakika() == eski.getHedefSureDakika()) {
                return p.getPlanId();
            }
        }
        return null;
    }

    private void gorevSil() {
        Integer id = seciliPlanId();
        if (id == null) { uyar("Önce tablodan bir görev seçin."); return; }
        int onay = JOptionPane.showConfirmDialog(this, "Seçili görev silinsin mi?", "Silme onayı",
                JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION
                && servisler.kayitServisi().planSilVeKayitlariKaldir(kullaniciId, id, servisler.planServisi())) {
            yenile();
        }
    }

    /** Diyar'ın GeriAlYigini ile son silinen planı (ve çalışma kayıtlarını) geri getirir. */
    private void silmeyiGeriAl() {
        if (servisler.kayitServisi().sonPlanSilmeyiGeriAl(kullaniciId, servisler.planServisi())) {
            yenile();
        } else {
            uyar("Geri alınacak bir silme yok.");
        }
    }

    /** Günün sonunda öğrencinin günü onaylaması (Diyar'ın GunlukTakipServisi). */
    private void gunuOnayla() {
        servisler.gunlukTakip().gunuOnayla(kullaniciId, secili);
        yenile();
        JOptionPane.showMessageDialog(this, "Gün onaylandı. Yeni bir kayıt eklenirse onay yeniden gerekir.");
    }

    /** Panel açılırken geçmişte tamamlanmamış (ertelenmemiş) plan varsa öğrenciyi uyarır. */
    private void gecikmisPlanlariHatirlat() {
        int sayi = 0;
        for (CalismaPlani p : servisler.gunlukTakip().gecikmisPlanlar(kullaniciId, LocalDate.now())) {
            if (!durumlar.al(p.getPlanId()).equals("ERTELENDI")) sayi++;
        }
        if (sayi > 0) {
            JOptionPane.showMessageDialog(this, "Geçmişte tamamlanmamış " + sayi
                    + " planın var. Takvimde ✘ ile işaretli günlere bakabilirsin.",
                    "Geciken Planlar", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private Integer seciliPlanId() {
        int satir = tablo.getSelectedRow();
        return satir < 0 ? null : (Integer) model.getValueAt(satir, 1);
    }

    private int yeniPlanId() {
        int en = 0;
        for (CalismaPlani p : planlar.listele()) {
            if (p.getPlanId() > en) en = p.getPlanId();
        }
        return en + 1;
    }

    // ---------- PROFİL (kayıt ekranında girilen bilgiler) ----------

    private void profilYukle() {
        Kullanici k = servisler.kullaniciBul(kullaniciId);
        if (k == null) {
            lblBilgi.setText("Kullanıcı bilgisi bulunamadı.");
            return;
        }
        lblBilgi.setText("Ad Soyad: " + k.getAd() + " " + k.getSoyad()
                + "     Okul: " + k.getBolum() + "     Sınıf: " + k.getSinif());
    }

    private void uyar(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }
}
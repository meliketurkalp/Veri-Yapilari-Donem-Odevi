package tr.edu.inonubm.studyapp.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.service.AramaSiralamaMotoru;

/** Aylık takvim görünümü: günlerde plan sayısı görünür, güne tıklayınca gün detayı açılır. */
@SuppressWarnings("serial")
public class TakvimEkrani extends JFrame {

    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final String[] GUNLER = { "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz" };
    private static final Color PLANLI_ARKAPLAN = new Color(225, 235, 255);

    private final List<CalismaPlani> planlar;
    private YearMonth ay = YearMonth.now();
    private JLabel lblAy;
    private JPanel izgara;

    /** Kullanıcı ID -> kullanıcı adı. null ise öğrenci görünümü (isim sütunu yok). */
    private final Map<Integer, String> adlar;

    public TakvimEkrani(List<CalismaPlani> planlar) {
        this(planlar, null);
    }

    /** Verilen plan listesi takvimde gösterilir. adlar doluysa (yönetici) gün detayında öğrenci adı da görünür. */
    public TakvimEkrani(List<CalismaPlani> planlar, Map<Integer, String> adlar) {
        this.adlar = adlar;
        this.planlar = new ArrayList<>(planlar);

        setTitle("METADS - Takvim");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(GirisEkrani.ARKAPLAN);
        getContentPane().setLayout(new BorderLayout());

        getContentPane().add(ustBant(), BorderLayout.NORTH);
        getContentPane().add(takvimAlani(), BorderLayout.CENTER);

        ayiCiz();
    }

    // ---------- ARAYÜZ ----------

    private JPanel ustBant() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(GirisEkrani.LACIVERT);
        p.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        lblAy = new JLabel("", SwingConstants.CENTER);
        lblAy.setFont(GirisEkrani.BASLIK);
        lblAy.setForeground(Color.WHITE);
        p.add(lblAy, BorderLayout.CENTER);

        JButton btnOnceki = ustButon("◀");
        btnOnceki.addActionListener(e -> {
            ay = ay.minusMonths(1);
            ayiCiz();
        });
        JButton btnSonraki = ustButon("▶");
        btnSonraki.addActionListener(e -> {
            ay = ay.plusMonths(1);
            ayiCiz();
        });
        JButton btnBugun = ustButon("BUGÜN");
        btnBugun.setPreferredSize(new Dimension(100, 34));
        btnBugun.addActionListener(e -> {
            ay = YearMonth.now();
            ayiCiz();
        });

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sol.setOpaque(false);
        sol.add(btnOnceki);
        sol.add(btnSonraki);
        p.add(sol, BorderLayout.WEST);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        sag.setOpaque(false);
        sag.add(btnBugun);
        p.add(sag, BorderLayout.EAST);
        return p;
    }

    private JButton ustButon(String yazi) {
        JButton b = new JButton(yazi);
        GirisEkrani.butonStili(b, Color.WHITE, GirisEkrani.LACIVERT);
        b.setPreferredSize(new Dimension(50, 34));
        return b;
    }

    private JPanel takvimAlani() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(15, 25, 20, 25));

        JPanel baslik = new JPanel(new GridLayout(1, 7, 6, 6));
        baslik.setOpaque(false);
        for (String gun : GUNLER) {
            JLabel l = new JLabel(gun, SwingConstants.CENTER);
            l.setFont(GirisEkrani.KALIN);
            l.setForeground(GirisEkrani.GRI_YAZI);
            baslik.add(l);
        }
        p.add(baslik, BorderLayout.NORTH);

        izgara = new JPanel(new GridLayout(6, 7, 6, 6));
        izgara.setOpaque(false);
        p.add(izgara, BorderLayout.CENTER);
        return p;
    }

    // ---------- AY ÇİZİMİ ----------

    private void ayiCiz() {
        lblAy.setText(ay.getMonth().getDisplayName(TextStyle.FULL, TR) + " " + ay.getYear());
        izgara.removeAll();

        // Ayın ilk gününden önce kalan boş hücreler (hafta Pazartesi'den başlar)
        int bosHucre = ay.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i = 0; i < bosHucre; i++) {
            izgara.add(new JLabel());
        }

        LocalDate bugun = LocalDate.now();
        for (int gun = 1; gun <= ay.lengthOfMonth(); gun++) {
            LocalDate tarih = ay.atDay(gun);
            List<CalismaPlani> gunPlanlari = AramaSiralamaMotoru.tariheGoreFiltrele(planlar, tarih);
            izgara.add(gunHucresi(tarih, gunPlanlari, tarih.equals(bugun)));
        }

        // 6x7 ızgara dolsun diye kalan hücreler boş eklenir
        int toplam = bosHucre + ay.lengthOfMonth();
        for (int i = toplam; i < 42; i++) {
            izgara.add(new JLabel());
        }

        izgara.revalidate();
        izgara.repaint();
    }

    private JButton gunHucresi(LocalDate tarih, List<CalismaPlani> gunPlanlari, boolean bugunMu) {
        String altYazi = gunPlanlari.isEmpty() ? "&nbsp;" : gunPlanlari.size() + " plan";
        JButton b = new JButton("<html><center><b style='font-size:15px'>" + tarih.getDayOfMonth()
                + "</b><br><span style='font-size:10px'>" + altYazi + "</span></center></html>");

        if (gunPlanlari.isEmpty()) {
            GirisEkrani.butonStili(b, Color.WHITE, GirisEkrani.GRI_YAZI);
        } else {
            GirisEkrani.butonStili(b, PLANLI_ARKAPLAN, GirisEkrani.LACIVERT);
        }
        if (bugunMu) {
            b.setBorderPainted(true);
            b.setBorder(BorderFactory.createLineBorder(GirisEkrani.MAVI, 2));
        }
        b.addActionListener(e -> gunDetayiAc(tarih, gunPlanlari));
        return b;
    }

    // ---------- GÜN DETAYI ----------

    private void gunDetayiAc(LocalDate tarih, List<CalismaPlani> gunPlanlari) {
        JDialog d = new JDialog(this, "Gün Detayı", true);
        d.setSize(620, 400);
        d.setLocationRelativeTo(this);
        d.getContentPane().setLayout(new BorderLayout());
        d.getContentPane().setBackground(GirisEkrani.ARKAPLAN);

        JLabel baslik = new JLabel(tarih.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", TR)));
        baslik.setFont(GirisEkrani.BASLIK.deriveFont(20f));
        baslik.setForeground(Color.WHITE);
        JPanel ust = new JPanel(new BorderLayout());
        ust.setBackground(GirisEkrani.LACIVERT);
        ust.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        ust.add(baslik, BorderLayout.CENTER);
        d.getContentPane().add(ust, BorderLayout.NORTH);

        if (gunPlanlari.isEmpty()) {
            JLabel bos = new JLabel("Bu güne ait plan yok.", SwingConstants.CENTER);
            bos.setFont(GirisEkrani.NORMAL);
            bos.setForeground(GirisEkrani.GRI_YAZI);
            d.getContentPane().add(bos, BorderLayout.CENTER);
        } else {
            // Uzun planlar üstte olacak şekilde sırala
            List<CalismaPlani> sirali = new ArrayList<>(gunPlanlari);
            AramaSiralamaMotoru.sureyeGoreSirala(sirali);

            boolean yon = adlar != null;
            String[] kolonlar = yon
                    ? new String[] { "Öğrenci", "Ders", "Konu", "Hedef (dk)", "Açıklama" }
                    : new String[] { "Ders", "Konu", "Hedef (dk)", "Açıklama" };
            DefaultTableModel model = new DefaultTableModel(kolonlar, 0) {
                @Override
                public boolean isCellEditable(int satir, int kolon) { return false; }
            };
            long toplamDakika = 0;
            for (CalismaPlani p : sirali) {
                if (yon) {
                    model.addRow(new Object[] { adlar.getOrDefault(p.getKullaniciId(), "?"),
                            p.getDersAdi(), p.getKonu(), p.getHedefSureDakika(), p.getAciklama() });
                } else {
                    model.addRow(new Object[] { p.getDersAdi(), p.getKonu(),
                            p.getHedefSureDakika(), p.getAciklama() });
                }
                toplamDakika += p.getHedefSureDakika();
            }

            JTable tablo = new JTable(model);
            tablo.setRowHeight(28);
            tablo.setFont(GirisEkrani.NORMAL);
            tablo.getTableHeader().setFont(GirisEkrani.KALIN);
            JScrollPane kaydirma = new JScrollPane(tablo);
            kaydirma.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
            d.getContentPane().add(kaydirma, BorderLayout.CENTER);

            JLabel toplam = new JLabel(sirali.size() + " plan  |  Toplam hedef: " + toplamDakika + " dk");
            toplam.setFont(GirisEkrani.KALIN);
            toplam.setForeground(GirisEkrani.GRI_YAZI);
            toplam.setBorder(BorderFactory.createEmptyBorder(5, 20, 15, 20));
            d.getContentPane().add(toplam, BorderLayout.SOUTH);
        }
        d.setVisible(true);
    }
}

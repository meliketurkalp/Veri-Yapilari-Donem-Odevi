package tr.edu.inonubm.studyapp;

import tr.edu.inonubm.studyapp.gui.GirisEkrani;
import tr.edu.inonubm.studyapp.service.UygulamaServisleri;

/**
 * META-DS Bireysel Çalışma Planı ve Hedef Takip Sistemi Başlangıç ve Entegrasyon Sınıfı.
 * @author Melike Türkalp
 */

public class METADS_Plan {
    public static void main(String[] args) {
        UygulamaServisleri.getir();   // ortak listeler + servisler kurulur, dosyalar yüklenir
        GirisEkrani.main(args);       // GUI açılır
    }
}
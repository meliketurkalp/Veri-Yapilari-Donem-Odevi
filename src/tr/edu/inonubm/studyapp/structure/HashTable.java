package tr.edu.inonubm.studyapp.structure;

import java.io.*;
public class HashTable {
    Node dizi[];
    final int size=10;
    private final String DOSYA_YOLU="data/hash_kayitlari.txt" ;
    public HashTable(){
        dizi=new Node[size];

        for(int i=0; i<size;i++){ //for döngüsü dizinin içerisindeki ilk değerleri atamasını yapıyor
            dizi[i]=new Node();
        }
    }
    int indexUret(int key){ //eleman eklerken dizinin indis numarasına göre ekliyoruz bu yüzden dizi boyutuna göre mod aldık
        return Math.abs(key) % size;
    }
   public void ekle(int key ,String isim){
        bellegeEkle(key,isim);
        dosyayaKaydet();
        System.out.println(isim +" eklendi (indis: "+indexUret(key)+")");
    }
    void bellegeEkle(int key,String isim){
        int index = indexUret(key);
        Node eleman =new Node(key,isim);
        Node temp= dizi[index];

        while(temp.next!=null)//ilgili bağlı listenin sonuna ekleme yaptı
            temp=temp.next;

        temp.next=eleman;

    }
   public Node ara(int key){ //bir kayıt kayıt bulduğumuzda içindeki tüm bilgilere ulaşmak için node kullandık
        int index = indexUret(key);
        Node temp=dizi[index].next;
        while (temp !=null){
            if (temp.key==key){
                return temp;
            }
            temp=temp.next;
        }
        return null ;
    }
   public void guncelle(int key,String yeniIsim){
        Node bulunan = ara(key);
        if(bulunan !=null){
            bulunan.isim=yeniIsim;
            dosyayaKaydet();
            System.out.println(key+ " numaralı kayıt güncellendi");
        }else{
            System.out.println(key+ " numaralı kayıt bulunamadı") ;
        }
    }

   public void sil(int key){
        //düğümün hangi dizide bulunduğunu bulmalıyız
        int indis=indexUret(key);
        Node temp=dizi[indis].next;//dizinin içindeki null sayısı
        Node temp2=dizi[indis];//silme işlemi için gerkeli

        while (temp !=null){
            if (temp.key==key){
                temp2.next=temp.next;
                dosyayaKaydet();
                System.out.println(key+ " silindi");
                return;
            }
            temp2=temp;
            temp=temp.next;
        }
        System.out.println(key +" numaralı kayıt yok") ;
    }
    public void yazdir(){
        for(int i=0;i<size;i++){
            System.out.println("indis ["+i+"]:");
            Node temp= dizi[i].next;
            while (temp!= null){
                System.out.println("("+temp.key+"-"+temp.isim+")->");
                temp=temp.next;
            }
            System.out.println("null");
        }
    }
    public void dosyayaKaydet(){
        File dosya= new File(DOSYA_YOLU);//belirtilen dosya yolunu temsil eden file dosyası oluşturur
        if(dosya.getParentFile()!=null){// dosyanın içince bulunacağı bir üst klasör tanımlı mı diye bakar
            dosya.getParentFile().mkdirs();//eğer tanımlı değilse hata almamak için kendisi oluşturur
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dosya,false))){
            for(int i=0; i<size;i++){
                Node dugum = dizi[i].next;
                while (dugum != null) {
                    writer.write(dugum.key + ";" + dugum.isim);
                    writer.newLine();
                    dugum = dugum.next;
                }
            }
        }
        catch(IOException e){
            System.out.println("Dosyaya yazma hatası: "+e.getMessage()) ;
        }
    }
     public void dosyadanYukle() {
        File dosya = new File(DOSYA_YOLU);
        if (!dosya.exists()) {
            try {
                if (dosya.getParentFile() != null) dosya.getParentFile().mkdirs();
                dosya.createNewFile();
            } catch (IOException e) {
                System.out.println("Hash dosyası oluşturulamadı: " + e.getMessage());
            }
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                if (satir.trim().isEmpty()) continue;
                try {
                    String[] parcalar = satir.split(";", -1);
                    if (parcalar.length < 2) continue;
                    bellegeEkle(Integer.parseInt(parcalar[0].trim()), parcalar[1]);
                } catch (Exception e) {
                    System.out.println("Bozuk hash satırı atlandı: " + satir);
                }
            }
        } catch (IOException e) {
            System.out.println("Dosya okuma hatası: " + e.getMessage());
        }
    }

}

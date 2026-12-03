package tr.edu.inonubm.studyapp.deneme;

import tr.edu.inonubm.studyapp.structure.HashTable;

public class KarmaTabloDenemesi {
    public static void main(String[] args) {
        HashTable tablo = new HashTable();
        tablo.dosyadanYukle();
        tablo.yazdir();
    }
}

package tr.edu.inonubm.studyapp.structure;

public class Node {
   public int key;
   public String isim;
   public Node next;

    public Node(){
        this.next=null;
    }

    public Node(int key,String isim){
        this.key=key;
        this.isim=isim;
        this.next=null;
    }
}

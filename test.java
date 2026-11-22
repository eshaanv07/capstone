abstract class LibraryItem{
    private String id;
    private String title;

    public String getId(){
        return id;
    }

    public String getTitle(){
        return title;
    }

    public abstract String getType();
}

interface Borrowable{
    public int getFinePerDay();
}

class Book extends LibraryItem implements Borrowable{

    private String author;


    public int getFinePerDay(){
        return 2;
    }

    @Override 
    public String getType(){
        return "BOOK";
    }
}

class Magazine extends LibraryItem implements Borrowable{

    private String issue;
    public int getFinePerDay(){
        return 1;
    }

    @Override 
    public String getType(){
        return "MAGAZINE";
    }
}

class ReferenceBook extends LibraryItem{

    private String author;

    @Override 
    public String getType(){
        return "REFERENCE";
    }
}


public class test {
    public static void main(String[] args){

    } 

}

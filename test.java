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
//////////////////////////////////////////////////////////////////////////////////////

abstract class Member{

    private String id;
    private String name;

    public String getId(){
        return id;
    }

    public String getName(){
        return name;
    }

    public abstract int getMaxItems();

    public abstract int getLoanPeriodDays();
}


class Student extends Member{
    
    public int getMaxItems(){
        return 3;
    }

    public int getLoanPeriodDays(){
        return 14;
    }
}

class Staff extends Member{
    
    public int getMaxItems(){
        return 4;
    }

    public int getLoanPeriodDays(){
        return 21;
    }
}

class Faculty extends Member{
    
    public int getMaxItems(){
        return 5;
    }

    public int getLoanPeriodDays(){
        return 30;
    }
}


///////////////////////////////////////////////////////////////////////////////////////////////

public class test {
    public static void main(String[] args){

    } 

}

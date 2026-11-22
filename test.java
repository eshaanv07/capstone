import java.util.Map;
import java.util.Queue;
import java.util.HashMap;
import java.util.List;

abstract class LibraryItem{
    private String id;
    private String title;

    public LibraryItem(String id,String title){
        this.id=id;
        this.title=title;
    }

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

    public Book(String id,String title,String author){
        super(id,title);
        this.author=author;
    }

    @Override 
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

    public Magazine(String id,String title,String issue){
        super(id,title);
        this.issue=issue;
    }

    @Override 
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

    public ReferenceBook(String id,String title,String author){
        super(id,title);
        this.author=author;
    }

    @Override 
    public String getType(){
        return "REFERENCE";
    }
}
//////////////////////////////////////////////////////////////////////////////////////

abstract class Member{

    private String id;
    private String name;

    public Member(String id,String name){
        this.id=id;
        this.name=name;
    }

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

    public Student(String id,String name){
        super(id,name);
    }
    
    @Override 
    public int getMaxItems(){
        return 3;
    }

    @Override
    public int getLoanPeriodDays(){
        return 14;
    }
}

class Staff extends Member{

    public Staff(String id,String name){
        super(id,name);
    }
    
    @Override
    public int getMaxItems(){
        return 4;
    }

    @Override
    public int getLoanPeriodDays(){
        return 21;
    }
}

class Faculty extends Member{

    public Faculty(String id,String name){
        super(id,name);
    }
    
    @Override
    public int getMaxItems(){
        return 5;
    }

    @Override
    public int getLoanPeriodDays(){
        return 30;
    }
}

///////////////////////////////////////////////////////////////////////////////////////////////////////

class Loan{
    private LibraryItem item;
    private Member member;
    private int borrowedDay;
    private int dueDay;

    public Loan(LibraryItem item,Member member,int borrowedDay){
        this.item=item;
        this.member=member;
        this.borrowedDay=borrowedDay;
        this.dueDay=this.borrowedDay+member.getLoanPeriodDays();
    }

    public int getDueDay(){
        return dueDay;
    }

    public int calculateFine(int today){
        if(!(item instanceof Borrowable)){
            return 0;
        }

        int daysLate=Math.max(0,today-dueDay);
        Borrowable b=(Borrowable) item;
        return daysLate*b.getFinePerDay();
    };

    public boolean isOverdue(int today){
        return today>dueDay;

}
}
//////////////////////////////////////////////////////////////////////////////////////////////////
class ReturnResult{
    private int fine;
    private Member issuedTo;
    private int dueDay;
}

////////////////////////////////////////////////////////////////////////////////////////////////////
class InventoryEntry{
    private String itemId;
    String type;
    String status;
}
///////////////////////////////////////////////////////////////////////////////////////////////
/* 
class Library{
    private Map<String,LibraryItem>items;
    private Map<String,Member>members;
    private Map<String,Loan>activeLoans;
    private Map<String,Queue<Member>> reservations;
    private int currentDay;

    public void addItem(LibraryItem item){}

    public void addMember(Member member){}

    public Loan borrowItem(String memberId,String itemId){}

    public ReturnResult returnItem(String itemId){}

    public void reserveItem(String memberId,String itemId){}

    public int advanceDays(int days){}

    public List<LibraryItem> searchItems(String text){}

    public List<Loan> getMemberLoans(String memberId){} 

    public List<Loan> getOverdueLoans(){}

    public List<InventoryEntry> getInventory(){}


}
    */
    

/////////////////////////////////////////////////////////////////////////////////////////////////////
public class test {
    public static void main(String[] args){

    } 

}

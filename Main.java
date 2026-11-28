import java.util.Map;
import java.util.Queue;
import java.util.Scanner;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;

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

    public Member getMember(){
        return member;
    }

    public LibraryItem getItem(){
        return item;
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

    public ReturnResult(int fine,Member issuedTo,int dueDay){
        this.fine=fine;
        this.issuedTo=issuedTo;
        this.dueDay=dueDay;
    }

    public int getFine(){
        return fine;
    }

    public Member getIssuedTo(){
        return issuedTo;
    }

    public int getDueDay(){
        return dueDay;
    }
}

////////////////////////////////////////////////////////////////////////////////////////////////////
class InventoryEntry{
    private String itemId;
    private String type;
    private String status;

    public InventoryEntry(String itemId,String type,String status){
        this.itemId=itemId;
        this.type=type;
        this.status=status;
    }

    public String getItemId(){
        return itemId;
    }

    public String getType(){
        return type;
    }

    public String getStatus(){
        return status;
    }
}
//////////////////////////////////////////////////////////////////////////////////////////////////
abstract class LibraryException extends RuntimeException{
    public LibraryException(String message){
        super(message);
    };
}


class InvalidInputException extends LibraryException{
    public InvalidInputException(String message){
        super(message);
    }
}

class MemberNotFoundException extends LibraryException{
    public MemberNotFoundException(String id){
        super("member "+id+" not found");
    }
}

class ItemNotFoundException extends LibraryException{
    public ItemNotFoundException(String id){
        super("item "+id+" not found");
    }
}

class ItemNotOnLoanException extends LibraryException{
    public ItemNotOnLoanException(String id){
        super(id+" is not on loan");
    }
}

class ItemNotAvailableException extends LibraryException{
    public ItemNotAvailableException(String message){
        super(message);
    }
}

class BorrowLimitExceededException extends LibraryException{
    public BorrowLimitExceededException(String memberId,int max){
        super(memberId+" has reached the limit of "+max);
    }
}

class ReservationNotAllowedException extends LibraryException{
    public ReservationNotAllowedException(String message){
        super(message);
        }
}

///////////////////////////////////////////////////////////////////////////////////////////////

class Library{
    private Map<String,LibraryItem>items;
    private Map<String,Member>members;
    private Map<String,Loan>activeLoans;
    private Map<String,Queue<Member>> reservations;
    private int currentDay;

    public Library(){
        this.items=new HashMap<>();
        this.members=new HashMap<>();
        this.activeLoans=new HashMap<>();
        this.reservations=new HashMap<>();
        this.currentDay=0;
    }

    public int getCurrentDay(){
        return currentDay;
    }

    public void addItem(LibraryItem item){
        items.put(item.getId(),item);
    }

    public void addMember(Member member){
        members.put(member.getId(),member);
    }

 
    public Loan borrowItem(String memberId,String itemId){
        if(members.containsKey(memberId)==false){
            throw new MemberNotFoundException(memberId);
        }

        if(items.containsKey(itemId)==false){
            throw new ItemNotFoundException(itemId);
        }

        Member member=members.get(memberId);
        LibraryItem item=items.get(itemId);

        if(activeLoans.containsKey(itemId)==true){
            throw new ItemNotAvailableException(itemId + " is on loan");
        }

        if(item instanceof Borrowable==false){
            throw new ItemNotAvailableException(itemId + " cannot be borrowed");
        }


        int count=0;
        for(Loan loan:activeLoans.values()){
            if(loan.getMember().getId().equals(memberId)){
                count++;
            }
        }
        if(count>=member.getMaxItems()){
            throw new BorrowLimitExceededException(memberId,member.getMaxItems());
        }

        Loan loan=new Loan(item,member,currentDay);
        activeLoans.put(itemId,loan);
        
        return loan;
    }

    public ReturnResult returnItem(String itemId){
        if(items.containsKey(itemId)==false){
            throw new ItemNotFoundException(itemId);
        }

        if(activeLoans.containsKey(itemId)==false){
            throw new ItemNotOnLoanException(itemId);
        }

        Loan loan=activeLoans.get(itemId);
        int fine=loan.calculateFine(currentDay);

        activeLoans.remove(itemId);

        Member issuedTo=null;
        int dueDay=0;
        Queue<Member>queue=reservations.get(itemId);

        if(queue != null){

            int originalSize=queue.size();

            for(int i=0;i<originalSize;i++){
                Member member=queue.poll();
                
                int count=0;

                for(Loan activeLoan:activeLoans.values()){
                    if(activeLoan.getMember().getId().equals(member.getId())){
                        count++;
                    }
                }

                if(count >= member.getMaxItems()){
                    queue.add(member);
                    continue;
                }

                Loan newLoan=new Loan(items.get(itemId),member,currentDay);
                activeLoans.put(itemId,newLoan);
                issuedTo=member;
                dueDay=newLoan.getDueDay();
                break;
            }
            if(queue.isEmpty()){
                reservations.remove(itemId);
            }
        }

        return new ReturnResult(fine,issuedTo,dueDay);
    }

    public void reserveItem(String memberId,String itemId){

        if(members.containsKey(memberId)==false){
            throw new MemberNotFoundException(memberId);
        }

        if(items.containsKey(itemId)==false){
            throw new ItemNotFoundException(itemId);
        }

        Member member=members.get(memberId);
        LibraryItem item=items.get(itemId);

        if(item instanceof Borrowable==false){
            throw new ItemNotAvailableException(itemId + " cannot be borrowed");
        }

        if(activeLoans.containsKey(itemId)==false){
            throw new ReservationNotAllowedException(itemId +" is available");
        }

        if(activeLoans.get(itemId).getMember().getId().equals(memberId)){
            throw new ReservationNotAllowedException(memberId+" already has "+itemId);
        }

        Queue<Member>queue=reservations.get(itemId);

        if(queue != null){
            for(Member m:queue){
                if(m.getId().equals(memberId)){
                    throw new ReservationNotAllowedException(memberId+" already reserved "+itemId);
                }
            }
        }

        if(queue == null){
            queue=new LinkedList<>();
            reservations.put(itemId,queue);
        }

        queue.add(member);

    }
    
    public int advanceDays(int days){
        if(days<=0){
            throw new InvalidInputException("days must be positive");
        }

        currentDay+=days;

        return currentDay;
    }

    public List<LibraryItem> searchItems(String text){
        List<LibraryItem>results=new ArrayList<>();

        for(LibraryItem item:items.values()){
            if(item.getTitle().toLowerCase().contains(text.toLowerCase())){
                results.add(item);
            }
        }

        results.sort((a,b)->a.getTitle().compareToIgnoreCase(b.getTitle()));

        return results;
    }

     
    public List<Loan> getMemberLoans(String memberId){

        if(members.containsKey(memberId)==false){
            throw new MemberNotFoundException(memberId);
        }

        List<Loan>results=new ArrayList<>();

        for(Loan loan:activeLoans.values()){
            if(loan.getMember().getId().equals(memberId)){
                results.add(loan);
            }
        }

        results.sort((a,b)->{
            int result=Integer.compare(a.getDueDay(),b.getDueDay());
            if(result==0){
                result=a.getItem().getId().compareTo(b.getItem().getId());
            }
            return result;
        });
        return results;

    } 

    public List<Loan> getOverdueLoans(){

        List<Loan>results=new ArrayList<>();

        for(Loan loan:activeLoans.values()){
            if(loan.isOverdue(currentDay)){
                results.add(loan);
            }
        }

        results.sort((a,b)->{

            int daysLateA=currentDay-a.getDueDay();
            int daysLateB=currentDay-b.getDueDay();

            int result=Integer.compare(daysLateB,daysLateA);

            if(result==0){
                result=a.getItem().getId().compareTo(b.getItem().getId());
            }
            return result;
        });
        return results;
    }

    public List<InventoryEntry> getInventory(){
        List<InventoryEntry>results=new ArrayList<>();

        for(LibraryItem item:items.values()){
            String status;

            if(item instanceof ReferenceBook){
                status="NOT_BORROWABLE";
            }

            else if(activeLoans.containsKey(item.getId())){
                Loan loan=activeLoans.get(item.getId());
                status="ON_LOAN|"+loan.getMember().getId();
            }

            else{
                status="AVAILABLE";
            }

            InventoryEntry entry=new InventoryEntry(item.getId(),item.getType(),status);

            results.add(entry);
        }

        results.sort((a,b)->a.getItemId().compareTo(b.getItemId()));

        return results;

    }
}
    
///////////////////////////////////////////////////////////////////////////////////////////////
class InputValidator{} //unused class
///////////////////////////////////////////////////////////////////////////////////////////////

class CommandProcessor{
    private Library library;
    
    public CommandProcessor(){
        library=new Library();
    }

    public void run(){
        try(Scanner sc=new Scanner(System.in)){
            while(sc.hasNextLine()){
                String line=sc.nextLine();

                try{
                    processLine(line);
                }
                catch(LibraryException e){
                    System.out.println("ERROR "+e.getMessage());
                }
            }
        }
    }

    public void processLine(String line){
        String[] args=line.split("\\|");
        executeCommand(args);
    }

    public void executeCommand(String[] args){

        switch(args[0]){

            case "ADD_BOOK":
                library.addItem(new Book(args[1],args[2],args[3]));
                System.out.println("OK");
                break;

            case "ADD_MAGAZINE":
                library.addItem(new Magazine(args[1],args[2],args[3]));
                System.out.println("OK");
                break;

            case "ADD_REFERENCE":
                library.addItem(new ReferenceBook(args[1],args[2],args[3]));
                System.out.println("OK");
                break;

            case "ADD_MEMBER":
                Member member;

                switch(args[3].toUpperCase()){

                    case "STUDENT":
                        member=new Student(args[1],args[2]);
                        break;

                    case "STAFF":
                        member=new Staff(args[1],args[2]);
                        break;

                    case "FACULTY":
                        member=new Faculty(args[1],args[2]);
                        break;

                    default:
                        throw new InvalidInputException("Invalid member type");
                }

                library.addMember(member);
                System.out.println("OK");
                break;
            
            case "BORROW":
                Loan loan=library.borrowItem(args[1],args[2]);
                System.out.println("OK due on day " + loan.getDueDay());
                break;

            case "RETURN":
                ReturnResult result=library.returnItem(args[1]);
                if(result.getIssuedTo()==null){
                    System.out.println("OK fine "+result.getFine());
                }
                else{
                    System.out.println("OK fine "+result.getFine()+", issued to "+result.getIssuedTo().getId()+" due on day "+result.getDueDay());
                }
                break;

            case "ADVANCE":
                int today=library.advanceDays(Integer.parseInt(args[1]));
                System.out.println("OK today is day "+today);
                break;

            case "SEARCH":
                List<LibraryItem>searchResults=library.searchItems(args[1]);
                if(searchResults.isEmpty()){
                    System.out.println("NONE");
                }
                else{
                    for(LibraryItem item:searchResults){
                        System.out.println(item.getId()+"|"+item.getType()+"|"+item.getTitle());
                    }
                }
                break;

            case "LOANS":
                List<Loan> memberLoans=library.getMemberLoans(args[1]);
                if(memberLoans.isEmpty()){
                    System.out.println("NONE");
                }
                else{
                    for(Loan l:memberLoans){
                        System.out.println( l.getItem().getId() + "|"+l.getItem().getTitle()+"|"+l.getDueDay());
                    }
                }
                break;

            case "OVERDUE":
                List<Loan> overdueLoans=library.getOverdueLoans();
                if(overdueLoans.isEmpty()){
                    System.out.println("NONE");
                }
                else{
                    int currentDay=library.getCurrentDay();

                    for(Loan l:overdueLoans){
                        int daysLate=currentDay-l.getDueDay();
                        int fine=l.calculateFine(currentDay);

                        System.out.println(l.getItem().getId()+"|"+l.getMember().getId()+"|"+daysLate+"|"+fine);
                    }
                }
                break;

            case "INVENTORY":
                List<InventoryEntry> inventory=library.getInventory();
                if(inventory.isEmpty()){
                    System.out.println("NONE");
                }
                else{
                    for(InventoryEntry entry:inventory){
                        System.out.println(entry.getItemId()+"|"+entry.getType()+"|"+entry.getStatus());
                    }
                }
                break;

            case "RESERVE":
                library.reserveItem(args[1],args[2]);
                System.out.println("OK reserved");
                break;
        }
    }
}
/////////////////////////////////////////////////////////////////////////////////////////////////////

public class Main{

    public static void main(String[] args) {
        CommandProcessor processor=new CommandProcessor();
        processor.run();
       
    }
}


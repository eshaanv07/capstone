import java.util.Map;
import java.util.Queue;
import java.util.HashMap;
import java.util.LinkedList;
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
    String type;
    String status;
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
/* 
    public List<LibraryItem> searchItems(String text){}

    public List<Loan> getMemberLoans(String memberId){} 

    public List<Loan> getOverdueLoans(){}

    public List<InventoryEntry> getInventory(){}

*/
}
    
    

    

/////////////////////////////////////////////////////////////////////////////////////////////////////
public class test {

    public static void main(String[] args) {

        Library library = new Library();

        System.out.println("========== 1. ADD ITEMS ==========");

        library.addItem(new Book("B1", "Java Programming", "James"));
        library.addItem(new Book("B2", "C Programming", "Dennis"));
        library.addItem(new Book("B3", "Python", "Guido"));
        library.addItem(new Book("B4", "Data Structures", "Mark"));

        library.addItem(new Magazine("M1", "Tech Today", "January"));
        library.addItem(new ReferenceBook("R1", "Encyclopedia", "Oxford"));

        System.out.println("Items added successfully.");


        System.out.println("\n========== 2. ADD MEMBERS ==========");

        library.addMember(new Student("S1", "Aayan"));
        library.addMember(new Student("S2", "Rahul"));
        library.addMember(new Staff("ST1", "Amit"));
        library.addMember(new Faculty("F1", "Professor"));

        System.out.println("Members added successfully.");


        System.out.println("\n========== 3. SUCCESSFUL BORROWING ==========");

        try {
            library.borrowItem("S1", "B1");
            System.out.println("S1 borrowed B1 successfully.");

            library.borrowItem("S1", "B2");
            System.out.println("S1 borrowed B2 successfully.");

            library.borrowItem("S1", "B3");
            System.out.println("S1 borrowed B3 successfully.");
        }
        catch (LibraryException e) {
            System.out.println(e.getMessage());
        }


        System.out.println("\n========== 4. BORROW LIMIT TEST ==========");

        try {
            library.borrowItem("S1", "B4");
        }
        catch (LibraryException e) {
            System.out.println("Expected error: " + e.getMessage());
        }


        System.out.println("\n========== 5. ITEM ALREADY ON LOAN ==========");

        try {
            library.borrowItem("S2", "B1");
        }
        catch (LibraryException e) {
            System.out.println("Expected error: " + e.getMessage());
        }


        System.out.println("\n========== 6. REFERENCE BOOK BORROW TEST ==========");

        try {
            library.borrowItem("S2", "R1");
        }
        catch (LibraryException e) {
            System.out.println("Expected error: " + e.getMessage());
        }


        System.out.println("\n========== 7. INVALID MEMBER TEST ==========");

        try {
            library.borrowItem("S99", "B4");
        }
        catch (LibraryException e) {
            System.out.println("Expected error: " + e.getMessage());
        }


        System.out.println("\n========== 8. INVALID ITEM TEST ==========");

        try {
            library.borrowItem("S2", "B99");
        }
        catch (LibraryException e) {
            System.out.println("Expected error: " + e.getMessage());
        }


        System.out.println("\n========== 9. RESERVATION TESTS ==========");

        try {
            // B1 is currently borrowed by S1.
            library.reserveItem("S2", "B1");
            System.out.println("S2 reserved B1 successfully.");

            // Duplicate reservation.
            library.reserveItem("S2", "B1");
        }
        catch (LibraryException e) {
            System.out.println("Expected error: " + e.getMessage());
        }

        try {
            // Current borrower cannot reserve their own item.
            library.reserveItem("S1", "B1");
        }
        catch (LibraryException e) {
            System.out.println("Expected error: " + e.getMessage());
        }

        try {
            // M1 is available, so it cannot be reserved.
            library.reserveItem("S2", "M1");
        }
        catch (LibraryException e) {
            System.out.println("Expected error: " + e.getMessage());
        }

        try {
            // Reference books cannot be reserved.
            library.reserveItem("S2", "R1");
        }
        catch (LibraryException e) {
            System.out.println("Expected error: " + e.getMessage());
        }


        System.out.println("\n========== 10. SUCCESSFUL RETURN ==========");

        try {
            ReturnResult result = library.returnItem("B1");

            System.out.println("B1 returned successfully.");
            System.out.println("Fine: " + result.getFine());

            if (result.getIssuedTo() != null) {
                System.out.println(
                    "B1 automatically issued to: "
                    + result.getIssuedTo().getId()
                );
                System.out.println("New due day: " + result.getDueDay());
            }
        }
        catch (LibraryException e) {
            System.out.println(e.getMessage());
        }


        System.out.println("\n========== 11. RETURN AFTER AUTOMATIC ISSUE ==========");

try {
    ReturnResult result = library.returnItem("B1");

    System.out.println("B1 returned successfully from S2.");
    System.out.println("Fine: " + result.getFine());
}
catch (LibraryException e) {
    System.out.println("Expected error: " + e.getMessage());
}
        System.out.println("\n========== ALL TESTS COMPLETED ==========");
    }
}

package lms.service;

import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Loanable;
import lms.model.Reservable;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library {

    /*private List<LibraryItem> items = new ArrayList<>();
    private List<Member> members = new ArrayList<>();*/
    private final Repository<LibraryItem> items = new Repository<>(LibraryItem::getId);
    private final Repository<Member> members = new Repository<>(Member::getMemberId);

    // Method Overloading
    public void addItem(LibraryItem item) {
        items.add(item);
        //System.out.println("Added via addItem(LibraryItem): "+item.getTitle());
    }

    public void addItem(Book book) {
        items.add(book);
        //System.out.println("Added via addItem(Book): " +book.getTitle());
    }

    public void addItem(DVD dvd) {
        items.add(dvd);
        //System.out.println("Added via addItem(DVD): " +dvd.getTitle());
    }

    public void addMember(Member member) {
        members.add(member);
    }

    // I am Checking  whether an item ID already exists
    public boolean hasItem(String id) {
        /*for (LibraryItem item : items){
            if (item.getId().equals(id)){
                return true;
            }
        }
        return false;*/
        return items.exists(id);
    }

    // Get all members
    public List<Member> getMembers() {
        //return members;
        return members.findAll();
    }

    public void listItems() {
        System.out.println("\n--------------Library Items ----------------");

        for (LibraryItem item : items.findAll()) {
            System.out.println(item);
        }
    }

    public void listMembers() {
        System.out.println("\n--------------Library Members---------------");
        for (Member member : members.findAll()) {
            System.out.println(member);
        }
    }

    // Polymorphism
    public void printAllLateFees(int daysLate) {
        System.out.println("\n-------- Late fees if " + daysLate + " day(s) late -----------");

        for (LibraryItem item : items.findAll()) {
            System.out.println(item.getTitle() + ": " + item.calculateLateFee(daysLate));
        }
    }

    // instanceof
    public void streamIfPossible(LibraryItem item) {
        if (item instanceof DVD dvd) {
            System.out.println("Streaming \"" + dvd.getTitle() + "\" (" + dvd.getDurationMinutes() + " min)I think ");
        } else {
            System.out.println(item.getTitle() + " can't be streamed___it isn't a DVD.");
        }
    }

    public void lend(Loanable thing, Member member) throws ItemNotAvailableException {
        thing.loan(member);
    }

    public void reserveIfPossible(LibraryItem item, Member member) {

        if (item instanceof Reservable r) {
            r.reserve(member);
        } else {
            System.out.println(item.getTitle() + " cannot be reserved.");
        }
    }

    public void printMembersByActivity() {

        List<Member> sortedMembers = new ArrayList<>(members.findAll());
        Collections.sort(sortedMembers);
        System.out.println("--------------- Members ranked by activity ---------------");

        for (Member member : sortedMembers) {
            System.out.println(member.getName() + "(" + member.getBorrowedCount() + " is  borrowed)");
        }
    }

    public Member findMember(String memberId) {
        return members.findById(memberId).orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    public LibraryItem findItem(String itemId) throws ItemNotAvailableException {
        return items.findById(itemId).orElseThrow(() -> new ItemNotAvailableException("No item with id '" + itemId + "'"));
    }

    public void borrowItem(String itemId, String memberId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);
        item.loan(member);
    }

    public List<LibraryItem> getItems() {
        //return items;
        return items.findAll();
    }

    public void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        item.returnItem();
    }

    public List<LibraryItem> search(String text) {
        String keyword = text.toLowerCase().trim();
        return items.search(item -> {
            boolean titleMatch = item.getTitle().toLowerCase().contains(keyword);
            boolean idMatch = item.getId().toLowerCase().contains(keyword);
            boolean authorMatch = false;
            if (item instanceof Book) {
                Book book = (Book) item;
                authorMatch = book.getAuthor().toLowerCase().contains(keyword);
            }
            return titleMatch || idMatch || authorMatch;
        });
    }

    public Map<String, Long> loansPerMember() {
        return items.findAll().stream().filter(item -> item.isBorrowed()).collect(
                Collectors.groupingBy(item -> item.getBorrower().getName(), TreeMap::new,
                        Collectors.counting()
                ));
    }

    public List<LibraryItem> availableItems() {

        return items.findAll().stream().filter(item -> !item.isBorrowed()).sorted(
                (item1, item2) -> item1.getTitle().compareToIgnoreCase(item2.getTitle())
        ).collect(Collectors.toList());
    }

}


